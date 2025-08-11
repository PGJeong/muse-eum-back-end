package com.muse_eum.app.stt.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.muse_eum.app.common.redis.RedisHandler;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.stt.repository.ConversationRecordRepository;
import com.muse_eum.app.stt.dto.ConversationMessage;
import java.util.ArrayList;
import java.util.List;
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
            String eventId,
            String artistUuid,
            String fanUuid,
            byte[] audio
    ) {
        MapRecord<String, >
        String key = RedisKeyGenerator.generateSttKey(artistUuid, fanUuid);

        List<Object> commonText = redisHandler.getList(key);

        List<ConversationMessage> messages = new ArrayList<>();

    }
}
