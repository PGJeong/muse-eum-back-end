package com.muse_eum.app.common.redis.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.muse_eum.app.common.redis.RedisHandler;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.common.redis.dto.WaitingRoomSessionDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class WaitingRoomSessionServiceImpl implements WaitingRoomSessionService{
    private final RedisHandler redisHandler;
    private final ObjectMapper objectMapper;

    @Override
    public void createWaitingRoomSession(Long eventId, WaitingRoomSessionDto waitingRoomSessionDto) {
        String key = RedisKeyGenerator.generateWaitingRoomSessionKey(eventId);
        redisHandler.putHash(key, waitingRoomSessionDto.toMap());
        log.info("Waitingroom session created for event {}, manager {}, : {}", eventId, waitingRoomSessionDto.getManagerUuid(), waitingRoomSessionDto);
    }

    @Override
    public void updateWaitingRoomSession(Long eventId, WaitingRoomSessionDto waitingRoomSessionDto) {
        String key = RedisKeyGenerator.generateWaitingRoomSessionKey(eventId);
        redisHandler.putHash(key, waitingRoomSessionDto.toMap());
        log.info("Waitingroom session update for event {}, manager {}, : {}", eventId, waitingRoomSessionDto.getManagerUuid(), waitingRoomSessionDto);
    }

    @Override
    public Optional<WaitingRoomSessionDto> getWaitingRoomSession(Long eventId) {
        String key = RedisKeyGenerator.generateWaitingRoomSessionKey(eventId);
        Map<Object, Object> sessionData = redisHandler.getHash(key);

        if(sessionData == null || sessionData.isEmpty()) {
            return Optional.empty();
        }
        WaitingRoomSessionDto dto = objectMapper.convertValue(sessionData, WaitingRoomSessionDto.class);
        return Optional.of(dto);
    }

    @Override
    public void updateWaitingRoomSessionStatus(Long eventId, String newStatus) {
        String key = RedisKeyGenerator.generateWaitingRoomSessionKey(eventId);
        // Redis Hash에서 'status' 필드만 업데이트 (VideoSessionDto에 status 필드가 있다고 가정)
        redisHandler.putHashField(key, "status", newStatus);
        log.info("Waitingroom session update for event {}, status: {}", eventId, newStatus);
    }

    @Override
    public Boolean deleteWaitingRoomSession(Long eventId) {
        String key = RedisKeyGenerator.generateWaitingRoomSessionKey(eventId);
        Boolean deleted = redisHandler.delete(key);
        log.info("WaitingRoom session deleted for event {}, artist {}, fan {}: {}", eventId, deleted);
        return deleted;
    }
}
