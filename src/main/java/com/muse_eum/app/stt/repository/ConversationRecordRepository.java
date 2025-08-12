package com.muse_eum.app.stt.repository;

import com.muse_eum.app.common.domain.ConversationRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConversationRecordRepository extends JpaRepository<ConversationRecord, Long> {

}
