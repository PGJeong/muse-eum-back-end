package com.muse_eum.app.room.service;

import com.muse_eum.app.common.redis.service.ArtistLanesService;
import com.muse_eum.app.common.redis.service.WaitingRoomQueueService;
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

    // 문자열 전용: status / epoch / dur / last_round 같은 키 전용
//    private final StringRedisTemplate stringRedisTemplate;
    private final org.springframework.data.redis.core.StringRedisTemplate stringRedisTemplate; // ✅ 명시


    private final RedissonClient redissonClient;
    private final RoundEngine roundEngine;

    private final ArtistLanesService artistLanesService;
    private final WaitingRoomQueueService waitingRoomQueueService;

    @Scheduled(fixedRate = 5_000) // 5초마다 틱 체크
    public void tick() {
        for (Long eventId : activeEvents()) {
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
        if (!"RUNNING".equals(status)) return;

        long epoch = Long.parseLong(req(base + "epoch"));
        int durSec = Integer.parseInt(req(base + "dur"));
        long lastRound = Long.parseLong(def(base + "last_round", "-1"));
        long nowRound = (System.currentTimeMillis() - epoch) / (durSec * 1000L);
        if (nowRound <= lastRound) return;

        // 라운드 시계 락(짧게): last_round 갱신 & 호출 동시성 제어
        RLock lock = redissonClient.getLock("lock:event:" + eventId + ":clock");
        boolean locked = false;
        try {
            locked = lock.tryLock(0, 10, TimeUnit.SECONDS); // 즉시 시도, 10초 보호
            if (!locked) return;

            // 재계산(경합 방지)
            long lr = Long.parseLong(def(base + "last_round", "-1"));
            long nr = (System.currentTimeMillis() - epoch) / (durSec * 1000L);
            if (nr <= lr) return;

            for (long r = lr + 1; r <= nr; r++) {
                var txs = roundEngine.rotateLane(eventId);   // A단계: 상태 전진 + 전이 산출
                roundEngine.applyTransitions(eventId, txs);  // B단계: 토큰/SSE/디스커넥트
                stringRedisTemplate.opsForValue().set(base + "last_round", String.valueOf(r));
            }

            // 종료 조건: waiting==0 && lanes 전부 빈칸
            boolean emptyLanes = artistLanesService.getLanes(eventId)
                    .stream().allMatch(s -> s == null || s.isBlank());
            Long w = waitingRoomQueueService.getWaitingRoomQueueSize(eventId);
            if (emptyLanes && (w == null || w == 0L)) {
                stringRedisTemplate.opsForValue().set(base + "status", "ENDED");
                stringRedisTemplate.opsForSet().remove("event:active", String.valueOf(eventId));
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

    // TODO: 실제 RUNNING 이벤트 목록으로 교체(DB/Redis SET 등)
    private List<Long> activeEvents() {
        Set<String> ids = stringRedisTemplate.opsForSet().members("event:active");
        if (ids == null || ids.isEmpty()) return List.of();
        return ids.stream().map(Long::valueOf).toList();
    }
}
