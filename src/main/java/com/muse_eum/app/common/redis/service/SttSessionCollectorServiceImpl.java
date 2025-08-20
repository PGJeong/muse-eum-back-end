package com.muse_eum.app.common.redis.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.muse_eum.app.common.redis.RedisHandler;
import com.muse_eum.app.stt.dto.SessionRequestDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SttSessionCollectorServiceImpl implements SttSessionCollectorService {
    
    private final RedisHandler redisHandler;
    private final ObjectMapper objectMapper;
    
    private static final String STT_SESSION_KEY_PREFIX = "stt:sessions:";
    
    private String generateKey(Long eventId) {
        return STT_SESSION_KEY_PREFIX + eventId;
    }
    
    @Override
    public void addSttSession(Long eventId, SessionRequestDto sessionRequestDto) {
        try {
            String key = generateKey(eventId);
            String jsonValue = objectMapper.writeValueAsString(sessionRequestDto);
            redisHandler.rightPushList(key, jsonValue);
            
            log.debug("[STT Sessions] Added session for event {}: {}", eventId, sessionRequestDto);
        } catch (JsonProcessingException e) {
            log.error("[STT Sessions] Failed to serialize SessionRequestDto for event {}", eventId, e);
        }
    }
    
    @Override
    public List<SessionRequestDto> getAllSttSessions(Long eventId) {
        try {
            String key = generateKey(eventId);
            List<Object> rawList = redisHandler.getList(key);
            
            if (rawList == null || rawList.isEmpty()) {
                log.debug("[STT Sessions] No sessions found for event {}", eventId);
                return new ArrayList<>();
            }
            
            List<SessionRequestDto> sessions = new ArrayList<>();
            for (Object obj : rawList) {
                try {
                    String jsonStr = obj.toString();
                    SessionRequestDto dto = objectMapper.readValue(jsonStr, SessionRequestDto.class);
                    sessions.add(dto);
                } catch (JsonProcessingException e) {
                    log.warn("[STT Sessions] Failed to deserialize session data for event {}: {}", eventId, obj, e);
                }
            }
            
            log.debug("[STT Sessions] Retrieved {} sessions for event {}", sessions.size(), eventId);
            return sessions;
            
        } catch (Exception e) {
            log.error("[STT Sessions] Failed to retrieve sessions for event {}", eventId, e);
            return new ArrayList<>();
        }
    }
    
    @Override
    public void clearSttSessions(Long eventId) {
        try {
            String key = generateKey(eventId);
            redisHandler.delete(key);
            
            log.info("[STT Sessions] Cleared all sessions for event {}", eventId);
        } catch (Exception e) {
            log.error("[STT Sessions] Failed to clear sessions for event {}", eventId, e);
        }
    }
}