package com.muse_eum.app.auth.service;

import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.auth.repository.UserRepository;
import com.muse_eum.app.common.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
// Spring Security가 로그인 시 사용자 정보를 가져오기 위해 자동으로 호출하는 인터페이스
public class CustomUserDetailsService {

    private final UserRepository userRepository;

    // Spring Security가 로그인 처리 과정에서 자동으로 UserDetailsService.loadUserByUsername()을 호출
    public UserDetails loadUserByUuid(String uuid) {
        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new UsernameNotFoundException("해당 UUID의 사용자를 찾을 수 없습니다."));
        return new CustomUserDetails(user);
    }
}
