package com.muse_eum.app.common.repository;

import com.muse_eum.app.common.domain.EventFan;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventFansRepository extends JpaRepository<EventFan, Long> {
    EventFan findByFanUuidAndEventId(String fanUuid, Long eventId);
}
