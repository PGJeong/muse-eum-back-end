package com.muse_eum.app.room.service;

import com.muse_eum.app.common.redis.service.ArtistLanesService;
import com.muse_eum.app.common.redis.service.VideoSessionIdListService;
import com.muse_eum.app.common.redis.service.WaitingRoomQueueService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventStarter {
    private final StringRedisTemplate stringRedisTemplate;// 문자열 전용
    private final ArtistLanesService lanesService;
    private final VideoSessionIdListService videoSessionIdListService;      // artistVideoSessionList
    private final WaitingRoomQueueService waitingRoomQueueService;         // 이미 구현됨
    private final RoundEngine roundEngine;                 // A/B 단계

    public void startEvent(long eventId, int durSec, boolean primeImmediately) {
        String base = "event:" + eventId + ":";

        // 0) 사전 검증
        List<String> sessionIdList = videoSessionIdListService.getVideoSessionIdList(eventId);
        if (sessionIdList == null || sessionIdList.isEmpty()) throw new IllegalStateException("세션 목록 비어있음");
        lanesService.initLanes(eventId, sessionIdList.size()); // ["", "", ...] 고정 길이

        long now = System.currentTimeMillis();
        stringRedisTemplate.opsForValue().set(base + "epoch", String.valueOf(now));
        stringRedisTemplate.opsForValue().set(base + "dur", String.valueOf(durSec));
        stringRedisTemplate.opsForValue().set(base + "last_round", "-1");       // 옵션 A: 첫 틱에 0라운드 전진
        stringRedisTemplate.opsForValue().set(base + "status", "RUNNING");

        // 하트비트가 돌 목록에 등록
        stringRedisTemplate.opsForSet().add("event:active", String.valueOf(eventId));

        if (primeImmediately) {
            // 옵션 B: 시작 즉시 0라운드 실행(바로 토큰 발급)
            var txs = roundEngine.rotateLane(eventId);
            roundEngine.applyTransitions(eventId, txs);
            stringRedisTemplate.opsForValue().set(base + "last_round", "0");
            // epoch=now 그대로 두면 다음 이동은 epoch+dur 시점에 일어남
        }
    }
}
