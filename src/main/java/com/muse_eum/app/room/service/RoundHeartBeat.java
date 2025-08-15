package com.muse_eum.app.room.service;

import com.muse_eum.app.common.domain.EventArtist;
import com.muse_eum.app.common.openvidu.OpenViduClient;
import com.muse_eum.app.common.redis.service.*;
import com.muse_eum.app.common.repository.EventArtistRepository;
import com.muse_eum.app.common.sse.service.SseEmitterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoundHeartBeat {

    private final StringRedisTemplate stringRedisTemplate;
    private final VideoSessionIdListService videoSessionIdListService;
    private final VideoSessionService videoSessionService;
    private final WaitingRoomSessionService waitingRoomSessionService;
    private final WaitingRoomQueueService waitingRoomQueueService;
    private final ArtistLanesService artistLanesService;

    private final OpenViduClient openViduClient;

    private final RedissonClient redissonClient;
    private final RoundEngine roundEngine;
    private final SseEmitterService sseEmitterService;
    private final EventArtistRepository eventArtistRepository;

    @Scheduled(fixedRate = 5_000) // 5초마다 틱 체크
    public void tick() {
        List<Long> activeEventIds = activeEvents();
//        log.info("[RoundHeartBeat] tick: activeEvents={}", activeEventIds); // Added logging
        for (Long eventId : activeEventIds) {
            try {
                advanceEvent(eventId);
            } catch (Exception e) {
                log.warn("advanceEvent 실패 eventId={} err={}", eventId, e.toString());
            }
        }
    }

    private void advanceEvent(long eventId) {
        String base = "event:" + eventId + ":";

        String status = stringRedisTemplate.opsForValue().get(base + "status");
        log.info("[RoundHeartBeat] advanceEvent for eventId {}: status={}", eventId, status); // Added logging
        if (!"RUNNING".equals(status)) return;

        long epoch = Long.parseLong(req(base + "epoch"));
        int durSec = Integer.parseInt(req(base + "dur"));
        long lastRound = Long.parseLong(def(base + "last_round", "-1"));
        long nowRound = (System.currentTimeMillis() - epoch) / (durSec * 1000L);

        log.info("[RoundHeartBeat] advanceEvent for eventId {}: epoch={}, durSec={}, lastRound={}, nowRound={}",
                eventId, epoch, durSec, lastRound, nowRound); // Added logging

        if (nowRound <= lastRound) return;

        // 라운드 시계 락(짧게): last_round 갱신 & 호출 동시성 제어
        RLock lock = redissonClient.getLock("lock:event:" + eventId + ":clock");
        boolean locked = false;
        try {
            // Changed wait time from 0 to 1 second
            locked = lock.tryLock(1, 10, TimeUnit.SECONDS); // Wait 1 second, lease 10 seconds
            if (!locked) {
                log.warn("[RoundHeartBeat] Failed to acquire lock for eventId {} after 1 second wait.", eventId); // Updated logging
                return;
            }
            log.info("[RoundHeartBeat] Lock acquired for eventId {}", eventId); // Added logging

            // 재계산(경합 방지)
            long lr = Long.parseLong(def(base + "last_round", "-1"));
            long nr = (System.currentTimeMillis() - epoch) / (durSec * 1000L);
            if (nr <= lr) {
                log.info("[RoundHeartBeat] EventId {} already processed for round {}. Skipping.", eventId, nr); // Added logging
                return;
            }

            for (long r = lr + 1; r <= nr; r++) {
                log.info("[RoundHeartBeat] Processing round {} for eventId {}", r, eventId); // Existing logging
                var txs = roundEngine.rotateLane(eventId);
                log.info("[RoundHeartBeat] EventId {} Round {} rotateLane transitions: {}", eventId, r, txs); // Added logging
                roundEngine.applyTransitions(eventId, txs);
                log.info("[RoundHeartBeat] EventId {} Round {} applyTransitions completed.", eventId, r); // Added logging
                stringRedisTemplate.opsForValue().set(base + "last_round", String.valueOf(r));
            }

            // 종료 조건: waiting==0 && lanes 전부 빈칸
            boolean emptyLanes = artistLanesService.getLanes(eventId)
                    .stream().allMatch(s -> s == null || s.isBlank());
            Long w = waitingRoomQueueService.getWaitingRoomQueueSize(eventId);

            log.info("[RoundHeartBeat] EventId {} end condition check: emptyLanes={}, waitingQueueSize={}",
                    eventId, emptyLanes, w); // Added logging

            if (emptyLanes && (w == null || w == 0L)) {
                stringRedisTemplate.opsForValue().set(base + "status", "ENDED");
                stringRedisTemplate.opsForSet().remove("event:active", String.valueOf(eventId));

                List<EventArtist> eventArtists = eventArtistRepository.findByEventId(eventId);
                for (EventArtist eventArtist : eventArtists) {
                    try {
                        sseEmitterService.sendArtistEventEnd(eventId, eventArtist.getArtistUuid());
                        log.info("Sent event end to artist {} for event {}", eventArtist.getArtistUuid(), eventId);
                    } catch (Exception e) {
                        log.error("Failed to send event end to artist {} for event {}", eventArtist.getArtistUuid(), eventId, e);
                    }
                }

                removeRedisSessionInfo(eventId);

                log.info("event {} ended (lanes empty & waiting empty)", eventId);
            }
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        } finally {
            if (locked && lock.isHeldByCurrentThread()) lock.unlock();
        }
    }

    private String req(String key) {
        String v = stringRedisTemplate.opsForValue().get(key);
        if (v == null) throw new IllegalStateException("missing key: " + key);
        return v;
    }

    private String def(String key, String dft) {
        String v = stringRedisTemplate.opsForValue().get(key);
        return v == null ? dft : v;
    }

    private List<Long> activeEvents() {
        Set<String> ids = stringRedisTemplate.opsForSet().members("event:active");
        if (ids == null || ids.isEmpty()) return List.of();
        return ids.stream().map(Long::valueOf).toList();
    }

    private void removeRedisSessionInfo(Long eventId) {
        String base = "event:" + eventId + ":";

        // 1) per-event 키 삭제 (epoch/dur/last_round/status)
        //    여러 키 한 번에 삭제
        stringRedisTemplate.delete(List.of(
                base + "epoch",
                base + "dur",
                base + "last_round"
        ));

        // 2) OpenVidu 세션 닫고, 우리 쪽 세션 메타 삭제
        List<String> sessions = videoSessionIdListService.getVideoSessionIdList(eventId);
        if (sessions != null) {
            for (String sessionId : sessions) {
                try {
                    videoSessionService.getVideoSession(sessionId).ifPresent(session -> {
                        try{
                            openViduClient.closeConnection(sessionId, session.getArtistConnectionId());
                        } catch(Exception e) {
                            log.debug("ignore close Artist Connection error sessionId={} err={}", sessionId, e.toString());
                        }
                    });
                    openViduClient.closeSession(sessionId); // 이미 닫혔으면 예외 무시
                } catch (Exception e) {
                    log.debug("ignore closeSession error sessionId={} err={}", sessionId, e.toString());
                }
                try {
                    videoSessionService.deleteVideoSession(sessionId);
                } catch (Exception e) {
                    log.debug("ignore deleteVideoSession error sessionId={} err={}", sessionId, e.toString());
                }
            }
        }

        // 3) 레인/세션ID 리스트 정리
        try {
            artistLanesService.deleteLanes(eventId);
        } catch (Exception e) {
            log.debug("ignore deleteLanes error eventId={} err={}", eventId, e.toString());
        }
        try {
            videoSessionIdListService.deleteVideoSessionIdListAll(eventId);
        }
        catch (Exception e) {
            log.debug("ignore deleteVideoSessionIdListAll error eventId={} err={}", eventId, e.toString());
        }
        // 대기열 정리
         try {
             waitingRoomSessionService.deleteWaitingRoomSession(eventId);
             waitingRoomQueueService.deleteWaitingRoomQueue(eventId);
         } catch (Exception ignored) {}
    }
}
