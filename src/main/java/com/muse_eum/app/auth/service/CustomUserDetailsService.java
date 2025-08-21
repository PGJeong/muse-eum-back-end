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
public class CustomUserDetailsService {

    private final UserRepository userRepository;

    public UserDetails loadUserByUuid(String uuid) {
        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new UsernameNotFoundException("해당 UUID의 사용자를 찾을 수 없습니다."));
        return new CustomUserDetails(user);
    }
}
