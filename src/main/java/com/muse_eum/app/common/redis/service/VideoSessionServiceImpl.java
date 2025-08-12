package com.muse_eum.app.common.redis.service;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.muse_eum.app.common.enums.SessionStatus;
import com.muse_eum.app.common.redis.RedisHandler;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.common.redis.dto.VideoSessionDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class VideoSessionServiceImpl implements VideoSessionService {
    private final RedisHandler redisHandler;
    private final ObjectMapper objectMapper;

    @Override
    public void createVideoSession(Long eventId, String artistUuid, VideoSessionDto sessionDto) {
        String key = RedisKeyGenerator.generateVideoSessionKey(eventId, artistUuid);
        redisHandler.putHash(key, sessionDto.toMap());
        log.info("Video session created for event {}, artist {}, : {}", eventId, artistUuid, sessionDto);
    }

    @Override
    public void updateVideoSession(Long eventId, String artistUuid, VideoSessionDto sessionDto) {
        String key = RedisKeyGenerator.generateVideoSessionKey(eventId, artistUuid);
        redisHandler.putHash(key, sessionDto.toMap());
        log.info("Video session updated for event {}, artist {}, session : {}", eventId, artistUuid, sessionDto);
    }

    @Override
    public Optional<VideoSessionDto> getVideoSession(Long eventId, String artistUuid) {
        String key = RedisKeyGenerator.generateVideoSessionKey(eventId, artistUuid);
        return getVideoSession(key);
    }

    @Override
    public Optional<VideoSessionDto> getVideoSession(String videoSessionKey) {
        Map<Object, Object> sessionData = redisHandler.getHash(videoSessionKey);

        if(sessionData == null || sessionData.isEmpty()) {
            return Optional.empty();
        }
        VideoSessionDto dto = objectMapper.convertValue(sessionData, VideoSessionDto.class);
        return Optional.of(dto);
    }


    /**
     * 팬 입장 시 상태 변경
     */
    @Override
    public void updateVideoSessionStatusEnteredFan(Long eventId, String artistUuid, String fanUuid, String connectionId) {
        String key = RedisKeyGenerator.generateVideoSessionKey(eventId, artistUuid);
        updateVideoSessionStatusEnteredFan(key, fanUuid, connectionId);
    }

    @Override
    public void updateVideoSessionStatusEnteredFan(String key, String fanUuid, String connectionId) {
        redisHandler.putHashField(key, "status", SessionStatus.ACTIVE);
        redisHandler.putHashField(key, "currentFanUuid", fanUuid);
        redisHandler.putHashField(key, "connectionId", connectionId);
        log.info("Video session status updated for session {}, fan {} to: {}", key, fanUuid, SessionStatus.ACTIVE);
    }

    /**
     * 팬 영상통화 연결 종료 시 상태 변경
     */
    @Override
    public void updateVideoSessionStatusOutFan(Long eventId, String artistUuid) {
        String key = RedisKeyGenerator.generateVideoSessionKey(eventId, artistUuid);
        updateVideoSessionStatusOutFan(key);
    }

    @Override
    public void updateVideoSessionStatusOutFan(String key) {
        redisHandler.putHashField(key, "status", SessionStatus.WAITING);
        redisHandler.putHashField(key, "currentFanUuid", null);
    }

    @Override
    public void updateVideoSessionStatus(Long eventId, String artistUuid, SessionStatus status) {
        String key = RedisKeyGenerator.generateVideoSessionKey(eventId, artistUuid);
        redisHandler.putHashField(key, "status", status);
    }

    @Override
    public void updateVideoSessionRecordingId(String key, String recordingId) {
        redisHandler.putHashField(key, "recordingId", recordingId);
    }
//    @Override
//    void updateVideoSessionRecordingId(String key, String recordingId) {
//        redisHandler.putHashField(key, "recordingId", recordingId);
//    }

    @Override
    public Boolean deleteVideoSession(Long eventId, String artistUuid) {
        String key = RedisKeyGenerator.generateVideoSessionKey(eventId, artistUuid);
        return deleteVideoSession(key);
    }
    @Override
    public Boolean deleteVideoSession(String key) {
        Boolean deleted = redisHandler.delete(key);
        log.info("Video session deleted for session Id : {}, deleted : {}", key, deleted);
        return deleted;
    }
}
