package com.muse_eum.app.event.scheduler;

import com.muse_eum.app.common.domain.Event;
import com.muse_eum.app.common.enums.EventStatus;
import com.muse_eum.app.event.repository.EventRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventStatusScheduler {
    private final EventRepository eventRepository;

    @Transactional
    @Scheduled(fixedRate = 60 * 60 * 1000)
    public void updateEventStatus() {
        LocalDateTime now = LocalDateTime.now();

        List<Event> events = eventRepository.findAll();

        for (Event event : events) {
            if (now.isBefore(event.getStartAt())) {
                event.updateStatus(EventStatus.WAITING);
            } else if (now.isAfter(event.getEndAt())) {
                event.updateStatus(EventStatus.ENDED);
            } else {
                event.updateStatus(EventStatus.ONGOING);
            }

        }
    }
}
