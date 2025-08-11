package com.muse_eum.app.common.redis;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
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

    /**
     * Redis List에서 특정 값 제거
     *
     * @param key   리스트 키
     * @param count 제거할 요소의 개수 (0: 모든 일치하는 요소 제거, 양수: 앞에서부터 제거, 음수: 뒤에서부터 제거)
     * @param value 제거할 값
     * @return 제거된 요소의 개수
     */
    public Long removeListElement(String key, long count, Object value) {
        return redisTemplate.opsForList().remove(key, count, value);
    }

    // list 첫 번째 요소만 반환
    public Object getListFirstElement(String key) {
        List<Object> elements = redisTemplate.opsForList().range(key, 0, 0);
        return (!elements.isEmpty()) ? elements.get(0) : null;
    }

    public Long getListSize(String key) {
        return redisTemplate.opsForList().size(key); 
    }

    /**
     * Redis 리스트의 전체 요소를 반환합니다.
     *
     * @param key Redis 리스트 키
     * @return 리스트 전체 요소
     */
    public List<Object> getList(String key) {
        return redisTemplate.opsForList().range(key, 0, -1);
    }

    public Object popLeft(String key) {
        return redisTemplate.opsForList().leftPop(key);
    }

    // Sorted Set operations
    public Boolean addZSet(String key, Object value, double score) {
        return redisTemplate.opsForZSet().add(key, value, score);
    }

    public Set<Object> getZSetRange(String key, long start, long end) {
        return redisTemplate.opsForZSet().range(key, start, end);
    }

    /**
     * Sorted Set에서 가장 스코어가 낮은 (첫 번째) 요소 반환 Set이 비어있거나 요소가 없는 경우 null 반환
     *
     * @param key Sorted Set의 키
     * @return 첫 번째 요소 (없으면 null)
     */
    public Object getZSetFirstElement(String key) {
        Set<Object> elements = redisTemplate.opsForZSet().range(key, 0, 0);
        return (elements != null && !elements.isEmpty()) ? elements.iterator().next() : null;
    }

    public Map<String, Object> getZSetFirstElementWithScore(String key) {
        // ZSET의 rangeWithScores를 사용하여 인덱스 0부터 0까지 (첫 번째 요소)를 score와 함께 조회합니다.
        Set<ZSetOperations.TypedTuple<Object>> firstElement = redisTemplate.opsForZSet().rangeWithScores(key, 0, 0);

        // 조회된 결과가 없거나 비어있는 경우
        if (firstElement == null || firstElement.isEmpty()) {
            return Collections.emptyMap();
        }

        // 결과는 Set 형태로 반환되지만, 요청 범위가 0-0이므로 요소는 하나만 있습니다.
        ZSetOperations.TypedTuple<Object> tuple = firstElement.iterator().next();

        Map<String, Object> result = new HashMap<>();
        result.put("member", tuple.getValue());
        result.put("score", tuple.getScore());

        return result;
    }

    /**
     * Redis Sorted Set에서 특정 멤버를 제거합니다.
     *
     * @param key    Sorted Set의 키
     * @param values 제거할 멤버들
     * @return 제거된 멤버의 개수
     */
    public Long removeZSetElement(String key, Object... values) {
        return redisTemplate.opsForZSet().remove(key, values);
    }

    public String popMinFromZSetAsString(String key) {
        ZSetOperations.TypedTuple<Object> t = redisTemplate.opsForZSet().popMin(key);
        return (t == null) ? null : (String) t.getValue();
    }

    // Key operations
    public Boolean delete(String key) {
        return redisTemplate.delete(key);
    }

    public Boolean expire(String key, long timeout, TimeUnit unit) {
        return redisTemplate.expire(key, timeout, unit);
    }
}
