package com.muse_eum.app.common.redis.service;

import com.muse_eum.app.common.redis.RedisHandler;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.common.redis.dto.FanInQueueDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class WaitingRoomQueueServiceImpl implements WaitingRoomQueueService {
    private final RedisHandler redisHandler;

    /**
     * 대기실 큐에 팬을 추가 (스코어를 사용하여 순서 정렬. 스코어는 영상통화 순서 오름차순) FanInQueueDto 객체를 JSON 문자열로 직렬화하여 Sorted Set의 멤버로 저장하고, dto의
     * order 값을 스코어로 사용
     *
     * @param eventId       이벤트 ID
     * @return 추가 성공 여부
     */
    @Override
    public Boolean addFanToQueue(Long eventId, String fanUuid, Integer order) {
        String key = RedisKeyGenerator.generateWaitingRoomQueueKey(eventId);
        Boolean added = redisHandler.addZSet(key, fanUuid, (double) order);
        log.info("Fan {} added to waiting room queue for event {}. Score: {}. Added: {}",
                fanUuid, eventId, order, added);

        return added;
    }

    @Override
    public Object getFirstFanInQueue(Long eventId) {
        String key = RedisKeyGenerator.generateWaitingRoomQueueKey(eventId);
        // RedisHandler에서 Sorted Set의 첫 번째 요소를 조회
        Map<String, Object> firstFanData = redisHandler.getZSetFirstElementWithScore(key);
        if (firstFanData == null || firstFanData.isEmpty()) {
            log.info("No fan in waiting room queue for event {}", eventId);
            return null;
        }
        Map.Entry<String, Object> entry = firstFanData.entrySet().iterator().next();
        FanInQueueDto firstFan = new FanInQueueDto();
        firstFan.setFanUuid(entry.getKey());
        firstFan.setOrder(((Double) entry.getValue()).intValue());

        log.info("Retrieved first fan from waiting room queue for event {}: {}", eventId, firstFan.getFanUuid());
        return firstFan;
    }

    @Override
    public Boolean removeFanFromQueue(Long eventId, String fanUuid) {
        String key = RedisKeyGenerator.generateWaitingRoomQueueKey(eventId);

        Long removedCount = redisHandler.removeZSetElement(key, fanUuid); // Object... values에 FanInQueueDto 객체 전달
        log.info("Fan {} removed from waiting room queue for event {}. Removed count: {}", fanUuid, eventId,
                removedCount);
        return removedCount != null && removedCount > 0; // 제거된 개수가 1 이상이면 true
    }

    @Override
    public Boolean deleteWaitingRoomQueue(Long eventId) {
        String key = RedisKeyGenerator.generateWaitingRoomQueueKey(eventId);
        Boolean deleted = deleteWaitingRoomQueue(key);
        log.info("Waiting room queue deleted for event {}: {}", eventId, deleted);
        return deleted;
    }

    public Boolean deleteWaitingRoomQueue(String key) {
        Boolean deleted = redisHandler.delete(key);
        log.info("Waiting room queue deleted for event {}: {}", key, deleted);
        return deleted;
    }

    @Override
    public String popFanFromWaitingRoomQueue(Long eventId) {
        String key = RedisKeyGenerator.generateWaitingRoomQueueKey(eventId);
        Object popped = redisHandler.popMinFromZSet(key);   // 조회 + 삭제 = 1회 왕복
        if (popped == null) {
            log.info(" 대기 큐에 아무도 없음 {}", eventId);
            return null;
        }
        String fanUuid = (String) popped;
        log.info("대기 큐에서 첫 번째 팬 pop {} for event {}", fanUuid, eventId);
        return fanUuid;
    }

    @Override
    public Long getWaitingRoomQueueSize(Long eventId) {
        String key = RedisKeyGenerator.generateWaitingRoomQueueKey(eventId);
        return redisHandler.getListSize(key);
    }
}
