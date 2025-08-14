package com.muse_eum.app.stt.service;

import com.muse_eum.app.common.domain.ConversationRecord;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.exception.BaseException;
import com.muse_eum.app.stt.repository.ConversationRecordRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConversationSummaryUpdater {

    private final ConversationRecordRepository conversationRecordRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateSummary(Long conversationRecordId, String summary) {
        log.info("대화 요약본 저장 시작");
        ConversationRecord record = conversationRecordRepository.findById(conversationRecordId)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_CONVERSATION_RECORD));
        record.updateSummary(summary);
    }
}