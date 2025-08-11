package com.muse_eum.app.stt.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.muse_eum.app.common.redis.RedisHandler;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.stt.repository.ConversationRecordRepository;
import com.muse_eum.app.stt.dto.ConversationMessage;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class SttServiceImpl implements SttService {

    private final RedisHandler redisHandler;
    private final StringRedisTemplate redisTemplate;
    private final ConversationRecordRepository conversationRecordRepository;
    private final ObjectMapper objectMapper;

    private static final String STREAM_KEY = "stt:queue";

    @Override
    public void enque(
            String speakerUuid,
            String sessionId,
            Long eventId,
            String artistUuid,
            String fanUuid,
            byte[] audio
    ) {
        MapRecord<String, Object, Object> record = MapRecord.create(STREAM_KEY, Map.of(
                "speakerUuid", speakerUuid,
                "sessionId", sessionId,
                "eventId", eventId,
                "artistUuid", artistUuid,
                "fanUuid", fanUuid,
                "audio", java.util.Base64.getEncoder().encodeToString(audio), //binary -> base24
                "chunkId", String.valueOf(System.currentTimeMillis())
        ));
        redisTemplate.opsForStream().add(record);

    }
}
