package com.muse_eum.app.stt.repository;

import com.muse_eum.app.common.domain.ConversationRecord;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConversationRecordRepository extends JpaRepository<ConversationRecord, Long> {
    List<ConversationRecord> findTop3ByFanUuidAndArtistUuidOrderByCreatedAtDesc(
            String fanUuid,
            String artistUuid
    );
}
