package com.muse_eum.app.auth.service;

import com.muse_eum.app.auth.entity.RefreshToken;
import com.muse_eum.app.auth.repository.RefreshTokenRepository;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.exception.BaseException;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("rt-mysql")
@RequiredArgsConstructor
public class RefreshTokenServiceMySqlImpl implements RefreshTokenService {

    @Value("${jwt.refresh-expire-time}")
    private long refreshTokenValidityInMilliseconds;

    private final RefreshTokenRepository refreshTokenRepository;

    // Refresh Token 저장
    @Override
    public void saveRefreshToken(String userUuid, String token) {
        LocalDateTime expiry = LocalDateTime.now().plusSeconds(refreshTokenValidityInMilliseconds / 1000);

        RefreshToken refreshToken = RefreshToken.builder()
                .userUuid(userUuid)
                .token(token)
                .expiryAt(expiry)
                .build();

        refreshTokenRepository.save(refreshToken);
    }

    // Refresh Token 조회
    @Override
    public RefreshToken inquiryRefreshToken(String userUuid) {
        return refreshTokenRepository.findById(userUuid)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.TOKEN_NOT_VALID));
    }

    // Refresh Token 삭제
    @Override
    public void deleteRefreshToken(String userUuid) {
        refreshTokenRepository.deleteById(userUuid);
    }
}
