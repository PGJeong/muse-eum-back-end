package com.muse_eum.app.common.redis.service;

import com.muse_eum.app.common.redis.RedisHandler;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.common.redis.dto.ChatSessionDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatSessionServiceImpl implements ChatSessionService {
    private final RedisHandler redisHandler;

    @Override
    public void updateChatSession(Long eventId, Long roomId, ChatSessionDto chatSessionDto) {
        String key = RedisKeyGenerator.generateChatSessionKey(eventId, roomId);
        redisHandler.putHash(key, chatSessionDto.toMap());
        log.info("Chat session updated for event {}, room {}: {}", eventId, roomId, chatSessionDto);

    }

    @Override
    public Map<Object, Object> getChatSession(Long eventId, Long roomId) {
        String key = RedisKeyGenerator.generateChatSessionKey(eventId, roomId);
        Map<Object, Object> sessionData = redisHandler.getHash(key);
        log.info("Chat session retrieved for event {}, room {}: {}", eventId, roomId, sessionData);
        return sessionData;
    }

    @Override
    public void updateChatSessionStatus(Long eventId, Long roomId, String newStatus) {
        String key = RedisKeyGenerator.generateChatSessionKey(eventId, roomId);
        // Redis Hash에서 'status' 필드만 업데이트
        redisHandler.putHashField(key, "status", newStatus);
        log.info("Chat session status updated for event {}, room {} to: {}", eventId, roomId, newStatus);
    }

    @Override
    public Boolean deleteChatSession(Long eventId, Long roomId) {
        String key = RedisKeyGenerator.generateChatSessionKey(eventId, roomId);
        Boolean deleted = redisHandler.delete(key);
        log.info("Chat session deleted for event {}, room {}: {}", eventId, roomId, deleted);
        return deleted;
    }
}
