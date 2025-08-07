package com.muse_eum.app.common.redis.service;

import com.muse_eum.app.common.redis.RedisHandler;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class MeetingRoomQueueServiceImpl implements MeetingRoomQueueService {
    private final RedisHandler redisHandler;

    @Override
    public void addFanToArtistQueue(Long eventId, String artistUuid, String fanUuid) {
        String key = RedisKeyGenerator.generateMeetingRoomQueueKey(eventId, artistUuid);
        redisHandler.rightPushList(key, fanUuid);
        log.info("Fan {} added to artist queue for event {}, artist {}. Key: {}", fanUuid, eventId, artistUuid, key);

    }

    @Override
    public Object getFirstFanInArtistQueue(Long eventId, String artistUuid) {
        String key = RedisKeyGenerator.generateMeetingRoomQueueKey(eventId, artistUuid);
        // Redis List의 0번째 인덱스 (가장 왼쪽) 요소 조회
        Object firstFan = redisHandler.getListFirstElement(key);
        log.info("Retrieved first fan from queue for event {}, artist {}: {}", eventId, artistUuid, firstFan);
        return firstFan;
    }

    @Override
    public Long removeFanFromArtistQueue(Long eventId, String artistUuid, Object fanUuid) {
        String key = RedisKeyGenerator.generateMeetingRoomQueueKey(eventId, artistUuid);
        Long removedCount = redisHandler.removeListElement(key, 1, Objects.toString(fanUuid));
        log.info("Fan {} removed from artist queue for event {}, artist {}. Removed count: {}", fanUuid, eventId,
                artistUuid, removedCount);
        return removedCount;
    }

    @Override
    public Boolean deleteArtistQueue(Long eventId, String artistUuid) {
        String key = RedisKeyGenerator.generateMeetingRoomQueueKey(eventId, artistUuid);
        Boolean deleted = redisHandler.delete(key);
        log.info("Artist queue deleted for event {}, artist {}: {}", eventId, artistUuid, deleted);
        return deleted;
    }

    @Override
    public Long meetingQeueSize(Long eventId, String artistUuid) {
        String key = RedisKeyGenerator.generateMeetingRoomQueueKey(eventId, artistUuid);
        return redisHandler.getListSize(key);
    }
}
