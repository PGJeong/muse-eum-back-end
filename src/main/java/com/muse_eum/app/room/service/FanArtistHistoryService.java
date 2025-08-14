package com.muse_eum.app.room.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class FanArtistHistoryService {

    private final StringRedisTemplate redisTemplate;

    private String getKey(Long eventId, String fanUuid) {
        return "event:" + eventId + ":fan:" + fanUuid + ":artists";
    }

    public void addArtistToFanHistory(Long eventId, String fanUuid, String artistUuid) {
        redisTemplate.opsForSet().add(getKey(eventId, fanUuid), artistUuid);
    }

    public Set<String> getArtistsForFan(Long eventId, String fanUuid) {
        return redisTemplate.opsForSet().members(getKey(eventId, fanUuid));
    }

    public void clearFanHistory(Long eventId, String fanUuid) {
        redisTemplate.delete(getKey(eventId, fanUuid));
    }
}
