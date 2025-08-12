package com.muse_eum.app.stt.service;

public interface ConversationRecordService {
    Long createConversationRecord(Long eventId, String artistUuid, String fanUuid);
    void createConversationRecordSummary(Long conversationRecordId);
}
