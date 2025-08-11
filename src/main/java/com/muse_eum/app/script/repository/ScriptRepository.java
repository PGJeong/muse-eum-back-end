package com.muse_eum.app.script.repository;

import com.muse_eum.app.common.domain.Script;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScriptRepository extends JpaRepository<Script, Long> {
    Optional<Script> findByEventIdAndArtistUuid(Long eventId, String artistUuid);

    List<Script> findByEventId(Long eventId);

    boolean existsByEventIdAndArtistUuid(Long eventId, String artistUuid);
}
