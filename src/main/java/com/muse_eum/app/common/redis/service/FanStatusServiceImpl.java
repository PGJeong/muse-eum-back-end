package com.muse_eum.app.common.redis.service;

import com.muse_eum.app.common.redis.RedisHandler;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.common.redis.dto.FanStatusDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class FanStatusServiceImpl implements FanStatusService {
    private final RedisHandler redisHandler;

    @Override
    public void updateFanStatus(String fanUuid, FanStatusDto fanStatusDto) {
        String key = RedisKeyGenerator.generateFanStatusKey(fanUuid);
        redisHandler.putHash(key, fanStatusDto.toMap());
        log.info("Fan status updated for fan {}: {}", fanUuid, fanStatusDto);
    }

    @Override
    public Map<Object, Object> getFanStatus(String fanUuid) {
        String key = RedisKeyGenerator.generateFanStatusKey(fanUuid);
        Map<Object, Object> statusData = redisHandler.getHash(key);
        log.info("Fan status retrieved for fan {}: {}", fanUuid, statusData);
        return statusData;
    }

    @Override
    public void updateFanOnlyStatus(String fanUuid, String newStatus) {
        String key = RedisKeyGenerator.generateFanStatusKey(fanUuid);
        // Redis Hash에서 'current_status' 필드만 업데이트
        redisHandler.putHashField(key, "current_status", newStatus);
        log.info("Fan {} current status updated to: {}", fanUuid, newStatus);

    }

    @Override
    public Boolean deleteFanStatus(String fanUuid) {
        String key = RedisKeyGenerator.generateFanStatusKey(fanUuid);
        Boolean deleted = redisHandler.delete(key);
        log.info("Fan status deleted for fan {}: {}", fanUuid, deleted);
        return deleted;

    }
}
