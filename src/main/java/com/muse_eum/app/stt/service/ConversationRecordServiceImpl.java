package com.muse_eum.app.stt.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.muse_eum.app.common.domain.ConversationRecord;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.exception.BaseException;
import com.muse_eum.app.common.redis.RedisHandler;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.stt.dto.ConversationMessage;
import com.muse_eum.app.stt.repository.ConversationRecordRepository;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConversationRecordServiceImpl implements ConversationRecordService {

    private final RedisHandler redisHandler;
    private final ObjectMapper objectMapper;
    private final ConversationRecordRepository conversationRecordRepository;
    private final OpenAIClientService openAIClientService;
    private final StringRedisTemplate redisTemplate;

    @Override
    @Transactional
    public Long createConversationRecord(Long eventId, String artistUuid, String fanUuid) {
        String key = RedisKeyGenerator.generateSttKey(eventId, artistUuid, fanUuid);

        // ★ 변경: 조용기(quiet) 확인 (최근 2초 동안 새 청크 없을 때까지 최대 3회 대기)
        String lastKey = "stt:last:" + eventId + ":" + artistUuid + ":" + fanUuid;
        for (int i = 0; i < 3; i++) {
            long last = 0L;
            String ts = redisTemplate.opsForValue().get(lastKey);
            if (ts != null) { try { last = Long.parseLong(ts); } catch (NumberFormatException ignore) {} }
            if (System.currentTimeMillis() - last >= 2000L) break; // QUIET_MS = 2s
            try { Thread.sleep(700L * (i + 1)); } catch (InterruptedException ignore) {}
        }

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
                                .summary("")
                                .build());

        redisHandler.delete(key);
        return conversationRecord.getId();
    }

    @Async
    @Override
    @Transactional
    public void createConversationRecordSummary(Long conversationRecordId) {
        ConversationRecord conversationRecord = conversationRecordRepository
                .findById(conversationRecordId).orElseThrow(
                        () -> new BaseException(BaseResponseStatus.NO_EXIST_CONVERSATION_RECORD));

        List<ConversationMessage> conversationMessages = null;
        try {
            conversationMessages = objectMapper.readValue(
                    conversationRecord.getContent(),
                    new TypeReference<List<ConversationMessage>>() {
                    }
            );
        } catch (JsonProcessingException e) {
            log.error("[Summary] JSON 파싱 실패: id={}, content={}",
                    conversationRecordId, conversationRecord.getContent(), e);
            throw new RuntimeException(e);
        }

        // ★ 변경: 빈 목록 방어
        if (conversationMessages == null || conversationMessages.isEmpty()) {
            conversationRecord.updateSummary("");
            return;
        }

        String summary;
        try {
            summary = openAIClientService.summaryTranscription(conversationMessages, 0.3);
        } catch (Exception e) {
            // ★ 변경: LLM 실패 시에도 null 저장 금지
            log.error("[Summary] 요약 API 실패: id={}", conversationRecordId, e);
            summary = "";
        }

        // ★ 변경: 길이 컷 (MySQL TEXT 안전선)
        if (summary != null && summary.length() > 65535) {
            summary = summary.substring(0, 65535);
        }

        conversationRecord.updateSummary(summary == null ? "" : summary);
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

    /** 배치 저장: 전체 세션 종료 후 한 번에 처리 */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public List<Long> finalizeBatch(List<Triplet> items) {
        if (items == null || items.isEmpty()) return List.of();

        // 1) 중복 제거(순서 보존)
        record K(Long e, String a, String f) {}
        Set<K> uniq = items.stream()
                .filter(t -> t != null && t.eventId()!=null && t.artistUuid()!=null && t.fanUuid()!=null)
                .map(t -> new K(t.eventId(), t.artistUuid(), t.fanUuid()))
                .collect(Collectors.toCollection(LinkedHashSet::new));

        List<Long> ids = new ArrayList<>(uniq.size());

        // 2) 순차 처리(필요하면 아래 주석처럼 소프트 병렬화도 가능)
        for (K k : uniq) {
            // (a) 멱등성 락: 같은 조합이 중복 호출돼도 1회만 저장
            String lockKey = "conv:finalize:lock:" + k.e() + ":" + k.a() + ":" + k.f();
            if (!tryLock(lockKey, 5)) { // 5분 TTL
                log.info("[BatchFinalize] skip locked {}", lockKey);
                continue;
            }

            try {
                // (b) 개별 저장: quiet/UNLINK는 createConversationRecord 안에 이미 구현됨
                Long id = createConversationRecord(k.e(), k.a(), k.f());
                if (id != null) ids.add(id);
            } catch (Exception ex) {
                log.error("[BatchFinalize] save failed e={}, a={}, f={}", k.e(), k.a(), k.f(), ex);
            }
        }

        log.info("[BatchFinalize] saved={}, requested={}", ids.size(), uniq.size());
        return ids;
    }

    /** 멱등성 락(SETNX). ttlMinutes 동안 1회만 진행 */
    private boolean tryLock(String key, int ttlMinutes) {
        try {
            Boolean ok = redisTemplate.opsForValue()
                    .setIfAbsent(key, "1", java.time.Duration.ofMinutes(ttlMinutes));
            return ok == null ? false : ok;
        } catch (Exception e) {
            log.warn("[BatchFinalize] lock error {}", key, e);
            return false;
        }
    }

    /** 배치 호출 용도의 단순 DTO (필요시 컨트롤러/서비스 계층에서 동일 필드명으로 전달) */
    public static record Triplet(Long eventId, String artistUuid, String fanUuid) {}
}
