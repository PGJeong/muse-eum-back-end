package com.muse_eum.app.common.repository;

import com.muse_eum.app.common.domain.Event;
import com.muse_eum.app.common.domain.EventArtist;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventArtistRepository extends JpaRepository<EventArtist, Long> {
    List<EventArtist> findByEventIdOrderByArtistOrderAsc(Long eventId);

    List<EventArtist> findByEventId(Long eventId);

    boolean existsByEventIdAndArtistUuid(Long eventId, String artistUuid);
}
