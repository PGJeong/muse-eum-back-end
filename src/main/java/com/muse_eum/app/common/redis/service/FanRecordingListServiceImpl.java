package com.muse_eum.app.common.redis.service;

import com.muse_eum.app.common.redis.RedisKeyGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FanRecordingListServiceImpl implements FanRecordingListService {
    private final StringRedisTemplate redis;
//    private String k(long id, String fan){ return "event:"+id+":fan:"+fan+":recordings"; }
    public void appendRecording(long eventId, String fanUuid, String recordingId){
        String key = RedisKeyGenerator.generateVideoRecordingListKey(eventId, fanUuid);
        if (recordingId!=null && !recordingId.isBlank())
            redis.opsForList().leftPush(key, recordingId);
    }

    public List<String> getRecordings(long eventId, String fanUuid){
        String key = RedisKeyGenerator.generateVideoRecordingListKey(eventId, fanUuid);
        return redis.opsForList().range(key, 0, -1);
    }

    public void clearRecordings(long eventId, String fanUuid){
        String key = RedisKeyGenerator.generateVideoRecordingListKey(eventId, fanUuid);
        redis.delete(key);
    }

    @Override
    public long getRecordingListSize(long eventId, String fanUuid) {
        String key = RedisKeyGenerator.generateVideoRecordingListKey(eventId, fanUuid);
        Long size = redis.opsForList().size(key);
        return size != null ? size : 0L;
    }
}
