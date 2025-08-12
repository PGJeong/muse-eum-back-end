package com.muse_eum.app.stt.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.muse_eum.app.common.redis.RedisHandler;
import com.muse_eum.app.stt.repository.ConversationRecordRepository;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.ObjectRecord;
import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class SttEnqueServiceImpl implements SttEnqueService {

    private final StringRedisTemplate redisTemplate;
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
        Map<String, String> payload = new HashMap<>();
        payload.put("speakerUuid", speakerUuid);
        payload.put("sessionId", sessionId);
        payload.put("eventId", String.valueOf(eventId));              // ✅ Long → String
        payload.put("artistUuid", artistUuid);
        payload.put("fanUuid", fanUuid);
        payload.put("audio", Base64.getEncoder().encodeToString(audio));
        payload.put("chunkId", String.valueOf(System.currentTimeMillis()));

        // MapRecord 로 전송 (StringRedisTemplate와 궁합 가장 안전)
        MapRecord<String, String, String> record = MapRecord.create(STREAM_KEY, payload);
        redisTemplate.opsForStream().add(record);

    }
}
