package com.muse_eum.app.common.redis.service;


import com.muse_eum.app.common.redis.RedisHandler;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.common.redis.dto.VideoSessionDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class VideoSessionServiceImpl implements VideoSessionService {
    private final RedisHandler redisHandler;

    @Override
    public void createVideoSession(Long eventId, String artistUuid, VideoSessionDto sessionDto) {
        String key = RedisKeyGenerator.generateVideoSessionKey(eventId, artistUuid);
        redisHandler.putHash(key, sessionDto.toMap());
        log.info("Video session created for event {}, artist {}, : {}", eventId, artistUuid, sessionDto);
    }

    @Override
    public void updateVideoSession(Long eventId, String artistUuid, String fanUuid, VideoSessionDto sessionDto) {
        String key = RedisKeyGenerator.generateVideoSessionKey(eventId, artistUuid);
        redisHandler.putHash(key, sessionDto.toMap());
        log.info("Video session updated for event {}, artist {}, fan {}: {}", eventId, artistUuid, fanUuid, sessionDto);
    }

    @Override
    public Map<Object, Object> getVideoSession(Long eventId, String artistUuid, String fanUuid) {
        String key = RedisKeyGenerator.generateVideoSessionKey(eventId, artistUuid);
        Map<Object, Object> sessionData = redisHandler.getHash(key);
        log.info("Video session retrieved for event {}, artist {}, fan {}: {}", eventId, artistUuid, fanUuid, sessionData);
        return sessionData;
    }

    @Override
    public void updateVideoSessionStatus(Long eventId, String artistUuid, String fanUuid, String newStatus) {
        String key = RedisKeyGenerator.generateVideoSessionKey(eventId, artistUuid);
        // Redis Hash에서 'status' 필드만 업데이트 (VideoSessionDto에 status 필드가 있다고 가정)
        redisHandler.putHashField(key, "status", newStatus);
        log.info("Video session status updated for event {}, artist {}, fan {} to: {}", eventId, artistUuid, fanUuid, newStatus);
    }

    @Override
    public Boolean deleteVideoSession(Long eventId, String artistUuid, String fanUuid) {
        String key = RedisKeyGenerator.generateVideoSessionKey(eventId, artistUuid);
        Boolean deleted = redisHandler.delete(key);
        log.info("Video session deleted for event {}, artist {}, fan {}: {}", eventId, artistUuid, fanUuid, deleted);
        return deleted;
    }
}
