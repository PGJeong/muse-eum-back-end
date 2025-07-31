package com.muse_eum.app.common.redis.service;

import com.muse_eum.app.common.redis.RedisHandler;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.common.redis.dto.FanInQueueDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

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
     * @param fanInQueueDto 대기열에 추가할 팬 정보
     * @return 추가 성공 여부
     */
    @Override
    public Boolean addFanToQueue(Long eventId, FanInQueueDto fanInQueueDto) {
        String key = RedisKeyGenerator.generateWaitingRoomQueueKey(eventId);

        Boolean added = redisHandler.addZSet(key, fanInQueueDto, (double) fanInQueueDto.getOrder());
        log.info("Fan {} added to waiting room queue for event {}. Score: {}. Added: {}",
                fanInQueueDto.getFanUuid(), eventId, fanInQueueDto.getOrder(), added);

        return added;
    }

    @Override
    public Object getFirstFanInQueue(Long eventId) {
        String key = RedisKeyGenerator.generateWaitingRoomQueueKey(eventId);
        // RedisHandler에서 Sorted Set의 첫 번째 요소를 조회
        Object firstFan = redisHandler.getZSetFirstElement(key);
        log.info("Retrieved first fan from waiting room queue for event {}: {}", eventId, firstFan);
        return firstFan;
    }

    @Override
    public Boolean removeFanFromQueue(Long eventId, String fanUuid) {
        String key = RedisKeyGenerator.generateWaitingRoomQueueKey(eventId);
        FanInQueueDto fanToRemove = new FanInQueueDto();
        fanToRemove.setFanUuid(fanUuid);

        Long removedCount = redisHandler.removeZSetElement(key, fanToRemove); // Object... values에 FanInQueueDto 객체 전달
        log.info("Fan {} removed from waiting room queue for event {}. Removed count: {}", fanUuid, eventId,
                removedCount);
        return removedCount != null && removedCount > 0; // 제거된 개수가 1 이상이면 true
    }

    @Override
    public Boolean deleteWaitingRoomQueue(Long eventId) {
        String key = RedisKeyGenerator.generateWaitingRoomQueueKey(eventId);
        Boolean deleted = redisHandler.delete(key);
        log.info("Waiting room queue deleted for event {}: {}", eventId, deleted);
        return deleted;
    }
}
