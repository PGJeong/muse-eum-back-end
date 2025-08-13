package com.muse_eum.app.photobook.repository;

import com.muse_eum.app.common.domain.Photobook;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PhotobookRepository extends JpaRepository<Photobook, Long> {
    List<Photobook> findByFanUuid(String uuid);

    boolean existsByFanUuid(String uuid);

    Optional<Photobook> findByEventId(Long eventId);

    Optional<Photobook> findByEventIdAndFanUuid(Long eventId, String fanUuid);

    boolean existsByEventId(Long eventId);

    boolean existsByEventIdAndFanUuid(Long eventId, String fanUuid);
}
