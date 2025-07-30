package com.muse_eum.app.auth.service;

import com.muse_eum.app.auth.repository.RefreshTokenRepository;
import com.muse_eum.app.auth.entity.RefreshToken;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.exception.BaseException;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    @Value("${jwt.refresh-expire-time}")
    private long refreshTokenValidityInMilliseconds;

    private final RefreshTokenRepository refreshTokenRepository;

    // Refresh Token 저장
    public void save(String userUuid, String token) {
        LocalDateTime expiry = LocalDateTime.now().plusSeconds(refreshTokenValidityInMilliseconds / 1000);

        RefreshToken refreshToken = RefreshToken.builder()
                .userUuid(userUuid)
                .token(token)
                .expiryAt(expiry)
                .build();

        refreshTokenRepository.save(refreshToken);
    }

    public RefreshToken getByUserUuid(String userUuid) {
        return refreshTokenRepository.findById(userUuid)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.TOKEN_NOT_VALID));
    }

    public void deleteByUserUuid(String userUuid) {
        refreshTokenRepository.deleteById(userUuid);
    }
}
