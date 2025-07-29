package com.muse_eum.app.auth.service;

import com.muse_eum.app.auth.dto.FanSignupRequest;
import com.muse_eum.app.auth.dto.LoginRequest;
import com.muse_eum.app.auth.dto.LoginResponse;
import com.muse_eum.app.auth.dto.SignupResponse;
import com.muse_eum.app.auth.repository.FanProfileRepository;
import com.muse_eum.app.auth.repository.UserRepository;
import com.muse_eum.app.common.domain.FanProfile;
import com.muse_eum.app.common.domain.User;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.enums.Provider;
import com.muse_eum.app.common.enums.UserType;
import com.muse_eum.app.common.exception.BaseException;
import com.muse_eum.app.common.security.JwtTokenProvider;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final FanProfileRepository fanProfileRepository;

    private static final String[] ADJECTIVES = {
            "행복한", "아름다운", "빠른", "귀여운", "용감한", "상냥한", "기발한", "조용한", "지혜로운", "화려한"
    };

    private static final String[] NOUNS = {
            "고양이", "호랑이", "펭귄", "사자", "토끼", "곰", "고래", "햄스터", "여우", "수달"
    };

    @Operation(summary = "통합 로그인")
    public LoginResponse login(LoginRequest request) {
        // 1. 사용자 이메일로 DB에서 조회
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BaseException(BaseResponseStatus.FAILED_TO_LOGIN));

        // 2. 비밀번호 검증
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BaseException(BaseResponseStatus.FAILED_TO_LOGIN);
        }

        // 3. JWT 토큰 생성
        String token = jwtTokenProvider.generateToken(user.getUuid(), user.getType());

        // 4. LoginResponse 생성 후 반환
        return LoginResponse.builder().accessToken(token).build();
    }

    @Transactional
    @Operation(summary = "팬 회원가입")
    public SignupResponse fanSignup(FanSignupRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BaseException(BaseResponseStatus.DISABLED_USER);
        }

        String uuid = UUID.randomUUID().toString();

        // User Entity 생성 및 저장
        User user = User.builder()
                .uuid(uuid)
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .type(UserType.FAN)
                .provider(Provider.NONE)
                .build();

        userRepository.save(user);

        // FanProfile Entity 생성 및 저장
        FanProfile fanProfile = FanProfile.builder()
                .uuid(uuid)
                .nickname(generateUniqueNickname())
                .language(request.getLanguage())
                .phone(request.getPhone())
                .birthDate(request.getBirthDate())
                .build();

        fanProfileRepository.save(fanProfile);

        return SignupResponse.builder().uuid(uuid).build();
    }

    private String generateUniqueNickname() {
        while (true) {
            String adjective = ADJECTIVES[(int) (Math.random() * ADJECTIVES.length)];
            String noun = NOUNS[(int) (Math.random() * NOUNS.length)];
            String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 4);
            String nickname = adjective + noun + suffix;

            if (!fanProfileRepository.existsByNickname(nickname)) {
                return nickname;
            }
        }
    }
}
