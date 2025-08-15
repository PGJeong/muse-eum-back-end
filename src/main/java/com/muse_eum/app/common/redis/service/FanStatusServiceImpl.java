package com.muse_eum.app.common.redis.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.muse_eum.app.common.redis.RedisHandler;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.common.redis.dto.FanStatusDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class FanStatusServiceImpl implements FanStatusService {
    private final RedisHandler redisHandler;
    private final ObjectMapper objectMapper;

    @Override
    public void updateFanStatus(String fanUuid, FanStatusDto fanStatusDto) {
        String key = RedisKeyGenerator.generateFanStatusKey(fanUuid);
        redisHandler.putHash(key, fanStatusDto.toMap());
        log.info("Fan status updated for fan {}: {}", fanUuid, fanStatusDto);
    }

    @Override
    public Optional<FanStatusDto> getFanStatus(String fanUuid) {
        String key = RedisKeyGenerator.generateFanStatusKey(fanUuid);
        Map<Object, Object> statusData = redisHandler.getHash(key);

        if (statusData == null || statusData.isEmpty()) {
            log.warn("No fan status found for fan {}", fanUuid);
            return Optional.empty();
        }

        log.info("Fan status retrieved for fan {}: {}", fanUuid, statusData);
        FanStatusDto fanStatus = objectMapper.convertValue(statusData, FanStatusDto.class);
        return Optional.of(fanStatus); 
    }

    @Override
    public void updateFanOnlyStatus(String fanUuid, String newStatus) {
        String key = RedisKeyGenerator.generateFanStatusKey(fanUuid);
        // Redis Hash에서 'current_status' 필드만 업데이트
        redisHandler.putHashField(key, "currentStatus", newStatus);
        log.info("Fan {} current status updated to: {}", fanUuid, newStatus);

    }

    @Override
    public void updateFanOnlyConnection(String fanUuid, String connectionId, String connectionToken) {
        log.info("현재 커넥션 아이디로 교체 fanUuid: {}, connectionId{}, connectionToken {}", fanUuid, connectionId, connectionToken);
        String key = RedisKeyGenerator.generateFanStatusKey(fanUuid);
        redisHandler.putHashField(key, "connectionId", connectionId);
        redisHandler.putHashField(key, "connectionToken", connectionToken);
        log.info("Fan {} current connection id updated to: {}", fanUuid, connectionId);
    }

    @Override
    public void updateFanEnteredSession(String fanUuid, String currentArtistUuid, String currentArtistName, String nextArtistUuid, String nextArtistName) {
        String key = RedisKeyGenerator.generateFanStatusKey(fanUuid);
        redisHandler.putHashField(key, "currentArtistUuid", currentArtistUuid);
        redisHandler.putHashField(key, "currentArtistName", currentArtistName);
        redisHandler.putHashField(key, "nextArtistUuid", nextArtistUuid);
        redisHandler.putHashField(key, "nextArtistName", nextArtistName);

    }
    @Override
    public void updateFanEnteredSession(String fanUuid, String currentSessionId){

        log.info("현재 세션 아이디로 교체 fanUuid: {}, fancurrentSessionId{}", fanUuid, currentSessionId);
        String key = RedisKeyGenerator.generateFanStatusKey(fanUuid);
        redisHandler.putHashField(key, "currentMeetingSession", currentSessionId);
    }

    @Override
    public Boolean deleteFanStatus(String fanUuid) {
        String key = RedisKeyGenerator.generateFanStatusKey(fanUuid);
        Boolean deleted = redisHandler.delete(key);
        log.info("Fan status deleted for fan {}: {}", fanUuid, deleted);
        return deleted;

    }
}
