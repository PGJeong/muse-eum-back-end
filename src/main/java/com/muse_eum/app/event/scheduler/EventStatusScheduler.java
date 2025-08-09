package com.muse_eum.app.event.scheduler;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventStatusScheduler {

    private final JdbcTemplate jdbc;

    @Scheduled(cron = "0 * * * * *")
    public void rollStatus() {
        LocalDateTime now = LocalDateTime.now();
        int toOngoing = jdbc.update("""
                    UPDATE events
                        SET status = 'ONGOING',
                            updated_at = ?
                    WHERE status = 'WAITING'
                        AND start_at <= ?
                        AND end_at > ?
                """, now, now, now);
        int toEnded = jdbc.update("""
                    UPDATE events
                        SET status = 'ENDED',
                            updated_at = ?
                    WHERE status = 'ONGOING'
                        AND end_at <= ?
                """, now, now);
        int fixEnded = jdbc.update("""
                    UPDATE events
                       SET status='ENDED',
                           updated_at = ?
                     WHERE status='WAITING'
                       AND end_at <= ?
                """, now, now);
        log.info("rollStatus - toOngoing={}, toEnded={}, fixEnded={}", toOngoing, toEnded, fixEnded);
    }
}
