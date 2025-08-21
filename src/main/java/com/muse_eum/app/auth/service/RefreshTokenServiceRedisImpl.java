package com.muse_eum.app.auth.service;

import com.muse_eum.app.auth.entity.RefreshToken;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.exception.BaseException;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@Profile("rt-redis")
@RequiredArgsConstructor
public class RefreshTokenServiceRedisImpl implements RefreshTokenService {

    @Value("${jwt.refresh-expire-time}")
    private long refreshTokenValidityInMilliseconds;

    private final RedisTemplate<String, RefreshToken> redisTemplate; // RefreshToken 직렬화에 맞춰진 RedisTemplate

    private String key(String userUuid) {
        return "rt:" + userUuid;
    }

    // Refresh Token 저장
    @Override
    public void saveRefreshToken(String userUuid, String token) {
        LocalDateTime expiry = LocalDateTime.now().plusSeconds(refreshTokenValidityInMilliseconds / 1000);

        RefreshToken refreshToken = RefreshToken.builder()
                .userUuid(userUuid)
                .token(token)
                .expiryAt(expiry)
                .build();

        // TTL을 Refresh Token 만료와 동일하게 설정
        redisTemplate.opsForValue().set(
                key(userUuid),
                refreshToken,
                refreshTokenValidityInMilliseconds,
                TimeUnit.MILLISECONDS
        );
    }

    // Refresh Token 조회
    @Override
    public RefreshToken inquiryRefreshToken(String userUuid) {
        RefreshToken refreshToken = redisTemplate.opsForValue().get(key(userUuid));

        if (refreshToken == null) {
            throw new BaseException(BaseResponseStatus.TOKEN_NOT_VALID);
        }

        return refreshToken;
    }

    // Refresh Token 삭제
    @Override
    public void deleteRefreshToken(String userUuid) {
        redisTemplate.delete(key(userUuid));
    }
}
