package com.muse_eum.app.common.redis.service;

import com.muse_eum.app.common.redis.RedisHandler;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class MeetingRoomEnteredFanServiceImpl implements MeetingRoomEnteredFanService {
    private final RedisHandler redisHandler;

    @Override
    public void setEnteredFan(Long eventId, String artistUuid, String fanUuid) {
        String key = RedisKeyGenerator.generateMeetingRoomEnteredFanKey(eventId, artistUuid);
        redisHandler.setString(key, fanUuid);

        log.info("Entered fan {} set for event {}, artist {}. Key: {}", fanUuid, eventId, artistUuid, key);
    }

    @Override
    public String getEnteredFans(Long eventId, String artistUuid) {
        // RedisKeyGenerator가 Long eventId를 받도록 가정하고 String.valueOf() 제거
        String key = RedisKeyGenerator.generateMeetingRoomEnteredFanKey(eventId, artistUuid);

        Object retrievedValue = redisHandler.getString(key);
        String fanId = (retrievedValue != null) ? retrievedValue.toString() : null;

        log.info("Retrieved entered fan for event {}, artist {}: {}", eventId, artistUuid, fanId);
        return fanId;
    }

    @Override
    public Boolean deleteEnteredFans(Long eventId, String artistUuid) {
        String key = RedisKeyGenerator.generateMeetingRoomEnteredFanKey(eventId, artistUuid);

        Boolean deleted = redisHandler.delete(key);
        log.info("Entered fan info deleted for event {}, artist {}: {}", eventId, artistUuid, deleted);

        return deleted;
    }
}
