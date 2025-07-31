package com.muse_eum.app.common.redis.service;

import com.muse_eum.app.common.redis.RedisHandler;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthVerificationServiceImpl implements AuthVerificationService {
    private final RedisHandler redisHandler;

    @Override
    public void saveAuthVerification(Long eventId, String fanUuid, Boolean verified) {
        String key = RedisKeyGenerator.generateAuthVerifiedKey(eventId, fanUuid);
        redisHandler.setString(key, verified.toString());
        log.info("Auth verification saved for event {}, fan {}: {}", eventId, fanUuid, verified);
    }

    @Override
    public Boolean getAuthVerification(Long eventId, String fanUuid) {
        String key = RedisKeyGenerator.generateAuthVerifiedKey(eventId, fanUuid);
        Object retrievedValue = redisHandler.getString(key);

        if (retrievedValue == null) {
            log.info("Auth verification not found for event {}, fan {}. Returning false.", eventId,
                    fanUuid); // Slf4j 로그로 변경
            return false; // 정보가 없으면 false 반환
        }
        // 조회된 String 값을 Boolean으로 변환. "true" 문자열만 true로 파싱됩니다.
        Boolean result = Boolean.parseBoolean(retrievedValue.toString());
        log.info("Auth verification retrieved for event {}, fan {}: {}", eventId, fanUuid, result); // Slf4j 로그로 변경
        return result;
    }

    @Override
    public Boolean deleteAuthVerification(Long eventId, String fanUuid) {
        String key = RedisKeyGenerator.generateAuthVerifiedKey(eventId, fanUuid);
        Boolean deleted = redisHandler.delete(key);
        log.info("Auth verification deleted for event {}, fan {}: {}", eventId, fanUuid, deleted); // Slf4j 로그로 변경
        return deleted;
    }
}
