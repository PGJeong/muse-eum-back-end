package com.muse_eum.app.stt.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.muse_eum.app.common.domain.ConversationRecord;
import com.muse_eum.app.common.redis.RedisHandler;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.stt.dto.ConversationMessage;
import com.muse_eum.app.stt.repository.ConversationRecordRepository;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConversationRecordServiceImpl implements ConversationRecordService {

    private final RedisHandler redisHandler;
    private final ObjectMapper objectMapper;
    private final ConversationRecordRepository conversationRecordRepository;

    @Override
    @Transactional
    public Long createConversationRecord(Long eventId, String artistUuid, String fanUuid) {
        String key = RedisKeyGenerator.generateSttKey(eventId, artistUuid, fanUuid);

        List<Object> raw = redisHandler.getList(key);
        if (raw == null || raw.isEmpty()) {
            return null;
        }

        List<ConversationMessage> messages = new ArrayList<>(raw.size());
        for (Object o : raw) {
            String s = (o instanceof byte[])
                    ? new String((byte[]) o, StandardCharsets.UTF_8)
                    : String.valueOf(o);
            s = normalizeJsonOnce(s, objectMapper); // "\"{...}\"" -> "{...}" 풀기 시도
            try {
                ConversationMessage msg = objectMapper.readValue(s, ConversationMessage.class);
                if (msg.getSpeaker() != null && msg.getMessage() != null) {
                    messages.add(msg);
                }
            } catch (Exception e) {
                log.warn("[ConversationRecord] skip invalid item: {}", s, e);
            }

        }

        if (messages.isEmpty()) {
            return null;
        }

        String payloadJson;

        try {
            payloadJson = objectMapper.writeValueAsString(messages);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

        ConversationRecord conversationRecord =
                conversationRecordRepository.save(
                ConversationRecord.builder()
                        .eventId(eventId)
                        .artistUuid(artistUuid)
                        .fanUuid(fanUuid)
                        .content(payloadJson)
                        .build());

        redisHandler.delete(key);

        return conversationRecord.getId();
    }

    private static String normalizeJsonOnce(String s, ObjectMapper om) {
        String trimmed = s.trim();
        if (trimmed.startsWith("\"") && trimmed.endsWith("\"")) {
            try {
                return om.readValue(trimmed, String.class);
            } catch (Exception ignore) {

            }
        }
        return s;
    }
}
