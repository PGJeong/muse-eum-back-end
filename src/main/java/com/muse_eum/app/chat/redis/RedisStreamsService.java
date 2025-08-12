package com.muse_eum.app.chat.redis;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.connection.stream.StreamReadOptions;
import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisStreamsService {

    private final StringRedisTemplate redis; // 문자열 기반이 Streams 필드 다루기 편함

    public String inboxKey(String userUuid) {
        // 인박스(Stream) 키
        // 인박스(Stream) : "chat:inbox:{userUuid}" 같은 사용자별 로그, 쓰기/읽기 가능
        return "chat:inbox:" + userUuid;
    }

    public String inboxGroup(String userUuid) {
        // 유저 단위 컨슈머 그룹명
        // 컨슈머 그룹 : 이 스트림을 어디까지 읽었는지, 누가 읽었지만 아직 확인(ACK) 안 했는지를 Redis가 관리해주는 단위
        // 사용 이유 : 스트림을 그룹 없이 그냥 XREAD로 읽으면, 읽은 위치를 직접 저장하고, 재전송/중복/오프라인 복구를 직접 구현해야
        return "inbox:" + userUuid;
    }

    // XGROUP: 해당 유저의 인박스와 컨슈머 그룹이 없다면 만들기
    public void ensureGroup(String userUuid) {
        final String key = inboxKey(userUuid);
        final String group = inboxGroup(userUuid);

        try {
            if (Boolean.FALSE.equals(redis.hasKey(key))) {
                // 스트림이 없으면 만들기 - Redis는 XGROUP CREATE 시 스트림이 없으면 에러 발생

                MapRecord<String, String, String> init =
                        StreamRecords.mapBacked(Map.of("init", "1")).withStreamKey(key);

                redis.opsForStream().add(init); // 더미 한 개 XADD
                log.debug("Created stream key={}", key);
            }

            // 그룹 생성 시도 (이미 있으면 BUSYGROUP 예외)
            redis.opsForStream().createGroup(key, ReadOffset.latest(), group); // XGROUP CREATE
            log.info("Created group '{}' for stream '{}'", group, key);

        } catch (DataAccessException e) {
            String msg = e.getMessage();
            if (msg != null && msg.contains("BUSYGROUP")) {
                // 이미 그룹 있음
                log.debug("Group '{}' already exists for '{}'", group, key);
            } else {
                // 기타 예외는 로그만 남기고 진행
                log.warn("ensureGroup failed: {}", msg);
            }
        } catch (Exception ex) {
            log.warn("ensureGroup unexpected error: {}", ex.getMessage(), ex);
        }
    }

    // XADD: 수신자 인박스에 새 메시지 저장
    // "/pub/chat.send"로 보낼 때, 즉시 푸시와 함께 기록
    public RecordId xaddToInbox(String messageId,   // 서버 생성 UUID
                                String senderUuid,
                                String receiverUuid,
                                String type,
                                String body,
                                long sentAt) {

        final String key = inboxKey(receiverUuid);

        Map<String, String> fields = new HashMap<>();
        fields.put("messageId", Objects.toString(messageId, ""));
        fields.put("senderUuid", Objects.toString(senderUuid, ""));
        fields.put("receiverUuid", Objects.toString(receiverUuid, ""));
        fields.put("type", Objects.toString(type, ""));
        fields.put("body", Objects.toString(body, ""));
        fields.put("sentAt", Long.toString(sentAt));

        // MapRecord로 생성
        MapRecord<String, String, String> record =
                StreamRecords.mapBacked(fields).withStreamKey(key);

        // 생성된 RecordId (예: 172334234-0) 반환
        return redis.opsForStream().add(record); // XADD (스트림에 메시지 추가)
    }

    // XREADGROUP: 미수신 + 신규 메시지 읽기 (인박스에서 마지막 ACK 이후 메시지 읽기)
    // 유저가 소켓을 구독할 때, 또는 재연결 직후 -> 서버가 이 함수를 호출해 미수신 메시지를 "/user/queue/chat"으로 전송
    public List<MapRecord<String, Object, Object>> readFromInbox(
            String userUuid,    // 유저 UUID
            String consumerId,  // 동일 유저의 여러 기기를 구분하는 이름(아무 유니크 문자열)
            long count,         // 읽기 최대 개수
            long blockMs) {     // 블로킹 대기(새 메시지를 잠깐 기다릴지) (ms, 0이면 non-blocking)

        final String key = inboxKey(userUuid);
        final String group = inboxGroup(userUuid);

        Consumer consumer = Consumer.from(group, consumerId); // 그룹 내 개별 소비자 이름
        StreamOffset<String> offset = StreamOffset.create(key, ReadOffset.lastConsumed()); // 마지막 ACK 이후부터 읽기

        StreamReadOptions options = StreamReadOptions.empty();
        if (count > 0) {
            options = options.count(count); // 한 번에 n개 읽기
        }
        if (blockMs > 0) {
            options = options.block(Duration.ofMillis(blockMs)); // blockMs ms동안 대기
        }

        // StringRedisTemplate의 제네릭 특성상 Object,Object로 반환됩니다.
        return redis.opsForStream().read(consumer, options, offset); // XREADGROUP (그룹 단위로 읽기)
    }

    // XACK: 수신 확인 후 PEL(미확인 목록)에서 제거 -> 중복 전송 방지
    // 서버가 해당 메시지를 성공적으로 푸시한 후 XACK
    public Long ackInbox(String userUuid, RecordId recordId) {
        final String key = inboxKey(userUuid);
        final String group = inboxGroup(userUuid);
        return redis.opsForStream().acknowledge(key, group, recordId); // XACK
    }
}
