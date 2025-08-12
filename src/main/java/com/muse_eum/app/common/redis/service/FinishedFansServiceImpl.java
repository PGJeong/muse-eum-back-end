package com.muse_eum.app.common.redis.service;


import lombok.RequiredArgsConstructor;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FinishedFansServiceImpl implements FinishedFansService {
    private final String KEY_FMT = "finished:%d"; // finished:{eventId}
    private final RedissonClient redisson;

    private String key(Long eventId) { return "finished:" + eventId; }

    @Override
    public void markFinished(Long eventId, String fanUuid) {
        redisson.getSet(key(eventId)).add(fanUuid);
    }

    @Override
    public boolean isFinished(Long eventId, String fanUuid) {
        return redisson.getSet(key(eventId)).contains(fanUuid);
    }

    @Override
    public void removeFinished(Long eventId, String fanUuid) {
        redisson.getSet(key(eventId)).remove(fanUuid);
    }

    @Override
    public void clearAllFinished(Long eventId) {
        redisson.getSet(key(eventId)).clear();
    }
}
