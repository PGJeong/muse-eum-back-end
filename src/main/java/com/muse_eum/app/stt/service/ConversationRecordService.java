package com.muse_eum.app.stt.service;

import java.util.List;

public interface ConversationRecordService {
    Long createConversationRecord(Long eventId, String artistUuid, String fanUuid);
    void createConversationRecordSummary(Long conversationRecordId);
    List<Long> finalizeBatch(List<ConversationRecordServiceImpl.Triplet> items);
}
