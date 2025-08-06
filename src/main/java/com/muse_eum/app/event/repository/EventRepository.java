package com.muse_eum.app.event.repository;

import com.muse_eum.app.common.domain.Event;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {
    Optional<Event> getEventById(Long id);

    List<Event> getEventsByNameContaining(String name);

    boolean existsById(Long id);

    boolean existsByIdAndManagerUuid(Long eventId, String managerUuid);
}
