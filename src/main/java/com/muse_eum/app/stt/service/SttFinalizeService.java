package com.muse_eum.app.stt.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class SttFinalizeService {

    private final ConversationRecordService conversationRecordService;

    /**
     * 팬의 전체 대화록을 DB에 저장하고, 요약본을 생성하여 업데이트합니다.
     * 이 과정은 비동기로 처리되어 메인 스레드를 차단하지 않습니다.
     */
    @Async
    public void saveAndSummarize(Long eventId, String artistUuid, String fanUuid) {
        try {
            log.info("[STT] 대화록 저장 시작: eventId={}, artistUuid={}, fanUuid={}", eventId, artistUuid, fanUuid);
            // 1. 전체 대화록을 Redis에서 가져와 DB에 저장
            Long recordId = conversationRecordService.createConversationRecord(eventId, artistUuid, fanUuid);

            if (recordId != null) {
                // 2. 저장된 대화록을 기반으로 요약본 생성 및 저장
                log.info("[STT] 대화록 요약 시작: recordId={}", recordId);
                conversationRecordService.createConversationRecordSummary(recordId);
                log.info("[STT] 대화록 요약 완료: recordId={}", recordId);
            } else {
                log.info("[STT] 저장할 대화 내용이 없어 요약을 건너뜁니다: eventId={}, fanUuid={}", eventId, fanUuid);
            }
        } catch (Exception e) {
            log.error("[STT] 대화록 저장 또는 요약 중 비동기 작업 실패: eventId={}, fanUuid={}", eventId, fanUuid, e);
        }
    }
}
