package com.muse_eum.app.chat.config;

import com.muse_eum.app.chat.dto.out.ChatPayloadDto;
import com.muse_eum.app.chat.infra.RedisStreamsService;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

@Slf4j
@Component
@RequiredArgsConstructor
public class SubscribeEventListener {

    private static final String USER_QUEUE_DEST = "/user/queue/chat";
    private static final int BATCH_SIZE = 200; // 한 번에 최대 읽어올 개수 (운영에 맞게 조절)

    private final SimpMessagingTemplate messagingTemplate;
    private final RedisStreamsService redisStreamsService;

    // STOMP SUBSCRIBE 이벤트 리스너. 사용자가 "/user/queue/chat"을 구독하는 순간 미수신 메시지를 일괄 푸시
    @EventListener
    public void onSubscribe(SessionSubscribeEvent event) {
        StompHeaderAccessor acc = StompHeaderAccessor.wrap(event.getMessage());

        // 목적지가 "/user/queue/chat" 이 아니면 무시
        String destination = acc.getDestination();
        if (destination == null || !USER_QUEUE_DEST.equals(destination)) {
            return;
        }

        // 사용자 식별자(uuid)와 세션ID 확보
        Principal principal = acc.getUser();
        if (principal == null) {
            log.warn("Subscribe without principal, destination={}", destination);
            return;
        }
        String userUuid = principal.getName(); // JwtPrincipalHandshakeHandler 에서 설정한 uuid
        String sessionId = acc.getSessionId(); // 세션 단위 consumerId로 사용

        // 인박스와 컨슈머 그룹이 없다면 만들기 (멱등)
        try {
            redisStreamsService.ensureGroup(userUuid);
        } catch (Exception e) {
            log.warn("ensureGroup failed: user={}, err={}", userUuid, e.getMessage());
        }

        // 미수신 + 신규(마지막 ACK 이후) 레코드 일괄 읽기 (논블로킹 반복)
        int delivered = 0;
        while (true) {
            List<MapRecord<String, Object, Object>> records =
                    redisStreamsService.readFromInbox(userUuid, consumerId(sessionId), BATCH_SIZE, 0);

            if (records == null || records.isEmpty()) {
                break; // 더 이상 보낼 것이 없으면 종료
            }

            for (MapRecord<String, Object, Object> rec : records) {
                try {
                    // MapRecord -> ChatPayloadDto 로 변환
                    ChatPayloadDto payload = toPayload(rec.getValue());

                    // 개인 큐로 전송
                    messagingTemplate.convertAndSendToUser(userUuid, "/queue/chat", payload);

                    // 전송 성공으로 간주하고 ACK
                    RecordId id = rec.getId();
                    redisStreamsService.ackInbox(userUuid, id);
                    delivered++;

                } catch (Exception e) {
                    // 개별 메시지 실패는 로깅만 하고 다음으로 진행 (재시도는 다음 구독/재연결 때 가능)
                    log.error("replay deliver failed: user={}, recId={}, err={}",
                            userUuid,
                            rec != null ? rec.getId() : null,
                            e.getMessage(), e);
                }
            }

            // 배치 크기보다 적게 왔으면 다음 루프 전에 종료(잔여 없음)
            if (records.size() < BATCH_SIZE) {
                break;
            }
        }

        if (delivered > 0 && log.isInfoEnabled()) {
            log.info("Replayed {} messages to user {}", delivered, userUuid);
        }
    }

    // consumerId는 같은 유저의 여러 기기를 구분하는 식별자
    private String consumerId(String sessionId) {
        return "sess-" + sessionId;
    }

    // Redis Streams의 필드-값 맵을 ChatPayloadDto로 변환
    private ChatPayloadDto toPayload(Map<Object, Object> fields) {
        String messageId = str(fields.get("messageId"), UUID.randomUUID().toString());
        String senderUuid = str(fields.get("senderUuid"), "");
        String receiverUuid = str(fields.get("receiverUuid"), "");
        String type = str(fields.get("type"), "TEXT");
        String body = str(fields.get("body"), "");
        long sentAt = parseLong(fields.get("sentAt"), System.currentTimeMillis());

        return ChatPayloadDto.builder()
                .messageId(messageId)
                .senderUuid(senderUuid)
                .receiverUuid(receiverUuid)
                .type(type)
                .body(body)
                .sentAt(sentAt)
                .build();
    }

    private String str(Object v, String def) {
        return v == null ? def : String.valueOf(v);
    }

    private long parseLong(Object v, long def) {
        try {
            return v == null ? def : Long.parseLong(String.valueOf(v));
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
