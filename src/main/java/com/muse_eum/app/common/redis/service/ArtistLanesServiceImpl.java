package com.muse_eum.app.common.redis.service;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // Added Slf4j import
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j // Added Slf4j annotation
public class ArtistLanesServiceImpl implements ArtistLanesService {
    private final org.springframework.data.redis.core.StringRedisTemplate redis; // ✅ 명시

    private String k(long id, String t){ return "event:"+id+":"+t; }

    public void initLanes(long eventId, int n){
        String key = k(eventId,"lanes");
        redis.delete(key);
        for (int i=0;i<n;i++) redis.opsForList().rightPush(k(eventId,"lanes"), "");
    }

    public List<String> getLanes(long eventId){
        List<String> v = redis.opsForList().range(k(eventId,"lanes"), 0, -1);
        log.info("[ArtistLanesService] getLanes for eventId {}: {}", eventId, v); // Added logging
        return v==null? List.of(): v;
    }

    public void replaceLanes(long eventId, List<String> next){
        // 원자 치환: DEL + RPUSH
        String key = k(eventId,"lanes");
        redis.delete(key);
        log.info("[ArtistLanesService] replaceLanes for eventId {}: next={}", eventId, next); // Added logging
        next.forEach(v -> redis.opsForList().rightPush(key, v==null? "": v));
    }

    public boolean areAllLanesEmpty(long eventId){
        return getLanes(eventId).stream().allMatch(s -> s==null || s.isBlank());
    }

    @Override
    public void deleteLanes(long eventId) {
        redis.delete(k(eventId, "lanes"));
    }
}