package com.muse_eum.app.common.redis.service;

import com.muse_eum.app.common.redis.RedisHandler;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RDeque;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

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
    public String getFirstFanInArtistQueue(Long eventId, String artistUuid) {
        String key = RedisKeyGenerator.generateMeetingRoomQueueKey(eventId, artistUuid);
        // Redis List의 0번째 인덱스 (가장 왼쪽) 요소 조회
        Object firstFanUuid = redisHandler.getListFirstElement(key);
        if (firstFanUuid != null) {
            String fanUuid = (String) firstFanUuid;
            log.info("Retrieved first fan from queue for event {}, artist {}: {}", eventId, artistUuid, fanUuid);
            return fanUuid;
        } else {
            log.info("No fans in queue for event {}, artist {}", eventId, artistUuid);
            return null; // 또는 빈 문자열 ""
        }
    }

    @Override
    public Long removeFanFromArtistQueue(Long eventId, String artistUuid, String fanUuid) {
        String key = RedisKeyGenerator.generateMeetingRoomQueueKey(eventId, artistUuid);
        Long removedCount = redisHandler.removeListElement(key, 1, fanUuid);
        log.info("Fan {} removed from artist queue for event {}, artist {}. Removed count: {}", fanUuid, eventId,
                artistUuid, removedCount);
        return removedCount;
    }

    @Override
    public Boolean deleteArtistQueue(Long eventId, String artistUuid) {
        String key = RedisKeyGenerator.generateMeetingRoomQueueKey(eventId, artistUuid);
        return deleteArtistQueue(key);
    }
    @Override
    public Boolean deleteArtistQueue(String key) {
        Boolean deleted = redisHandler.delete(key);
        log.info("Artist queue deleted for session Id {}: {}",key, deleted);
        return deleted;
    }

    @Override
    public Long getMeetingQueueSize(Long eventId, String artistUuid) {
        String key = RedisKeyGenerator.generateMeetingRoomQueueKey(eventId, artistUuid);
        return redisHandler.getListSize(key);
    }

    public String popFanFromQueue(Long eventId, String artistUuid) {
        String key = RedisKeyGenerator.generateMeetingRoomQueueKey(eventId, artistUuid);
        Object popped = redisHandler.popLeft(key);   // 조회 + 삭제 = 1회 왕복
        if (popped == null) {
            log.info("아티스트 세션 대기 큐에 아무도 없음 {}, artist {}", eventId, artistUuid);
            return null;
        }
        String fanUuid = (String) popped;
        log.info("세션 대기 큐에서 가장 빠른 팬 꺼내오기 {} for event {}, artist {}", fanUuid, eventId, artistUuid);
        return fanUuid;
    }
}
