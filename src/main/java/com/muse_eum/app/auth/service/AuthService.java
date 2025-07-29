package com.muse_eum.app.auth.service;

import com.muse_eum.app.auth.dto.FanSignupRequest;
import com.muse_eum.app.auth.dto.LoginRequest;
import com.muse_eum.app.auth.dto.LoginResponse;
import com.muse_eum.app.auth.dto.SignupResponse;
import com.muse_eum.app.auth.repository.FanProfileRepository;
import com.muse_eum.app.auth.repository.UserRepository;
import com.muse_eum.app.common.domain.FanProfile;
import com.muse_eum.app.common.domain.User;
import com.muse_eum.app.common.enums.Provider;
import com.muse_eum.app.common.enums.UserType;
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

    @Operation(summary = "통합 로그인")
    public LoginResponse login(LoginRequest request) {
        // 1. 사용자 이메일로 DB에서 조회
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        // 2. 비밀번호 검증
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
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
            throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");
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
                .nickname(request.getNickname())
                .language(request.getLanguage())
                .phone(request.getPhone())
                .birthDate(request.getBirthDate())
                .build();

        fanProfileRepository.save(fanProfile);

        return SignupResponse.builder().uuid(uuid).build();
    }
}
