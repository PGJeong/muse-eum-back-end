package com.muse_eum.app.script.repository;

import com.muse_eum.app.common.domain.Script;
import java.util.List;
import java.util.Optional;
import org.apache.poi.sl.draw.geom.GuideIf.Op;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScriptRepository extends JpaRepository<Script, Long> {
    Optional<Script> findByEventIdAndArtistUuid(Long eventId, String artistUuid);

    List<Script> findByEventId(Long eventId);
}
