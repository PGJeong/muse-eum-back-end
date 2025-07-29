package com.muse_eum.app.auth.service;

import com.muse_eum.app.auth.dto.FanSignupRequest;
import com.muse_eum.app.auth.repository.FanProfileRepository;
import com.muse_eum.app.auth.repository.UserRepository;
import com.muse_eum.app.common.domain.FanProfile;
import com.muse_eum.app.common.domain.User;
import com.muse_eum.app.common.enums.Provider;
import com.muse_eum.app.common.enums.UserType;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final FanProfileRepository fanProfileRepository;

    @Transactional
    @Operation(summary = "팬 회원가입")
    public UUID fanSignup(FanSignupRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");
        }

        UUID uuid = UUID.randomUUID();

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

        return uuid;
    }
}
