package com.muse_eum.app.common.redis;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class RedisHandler {
    private final RedisTemplate<String, Object> redisTemplate;
    // String operations
    public void setString(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }

    public Object getString(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    // Hash operations
    public void putHash(String key, Map<String, Object> hashData) {
        redisTemplate.opsForHash().putAll(key, hashData);
    }

    public Map<Object, Object> getHash(String key) {
        return redisTemplate.opsForHash().entries(key);
    }

    public void putHashField(String key, String field, Object value) {
        redisTemplate.opsForHash().put(key, field, value);
    }

    public Object getHashField(String key, String field) {
        return redisTemplate.opsForHash().get(key, field);
    }

    // List operations
    public void rightPushList(String key, Object value) {
        redisTemplate.opsForList().rightPush(key, value);
    }

    public List<Object> getListRange(String key, long start, long end) {
        return redisTemplate.opsForList().range(key, start, end);
    }

    // list 첫 번째 요소만 반환
    public Object getListFirstElement(String key) {
        List<Object> elements = redisTemplate.opsForList().range(key, 0, 0);
        return (!elements.isEmpty()) ? elements.get(0) : null;
    }

    // Sorted Set operations
    public Boolean addZSet(String key, Object value, double score) {
        return redisTemplate.opsForZSet().add(key, value, score);
    }

    public Set<Object> getZSetRange(String key, long start, long end) {
        return redisTemplate.opsForZSet().range(key, start, end);
    }

    /**
     * Sorted Set에서 가장 스코어가 낮은 (첫 번째) 요소 반환
     * Set이 비어있거나 요소가 없는 경우 null 반환
     * @param key Sorted Set의 키
     * @return 첫 번째 요소 (없으면 null)
     */
    public Object getZSetFirstElement(String key) {
        Set<Object> elements = redisTemplate.opsForZSet().range(key, 0, 0);
        return (elements != null && !elements.isEmpty()) ? elements.iterator().next() : null;
    }

    // Key operations
    public Boolean delete(String key) {
        return redisTemplate.delete(key);
    }

    public Boolean expire(String key, long timeout, TimeUnit unit) {
        return redisTemplate.expire(key, timeout, unit);
    }
}
