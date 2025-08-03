package com.muse_eum.app.common.config;

import com.muse_eum.app.auth.jwt.JwtTokenProvider;
import com.muse_eum.app.auth.jwt.JwtVerificationFilter;
import com.muse_eum.app.auth.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
@EnableMethodSecurity(prePostEnabled = true) // @PreAuthorize 사용 위해
public class SecurityConfig {

    private final JwtTokenProvider jwtTokenProvider;
    private final CustomUserDetailsService customUserDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() { // 비밀번호 암호화(BCrypt 해시)
        return new BCryptPasswordEncoder();
        /*
        평문 비밀번호 암호화: String encoded = passwordEncoder.encode("password123!");
        평문 및 암호화된 비밀번호 비교: boolean isMatch = passwordEncoder.matches("password123!", encoded);
         */
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())        // CSRF 비활성화 (쿠키 기반 인증이 아님)
                .formLogin(form -> form.disable())   // 기본 로그인 폼 비활성화
                .httpBasic(basic -> basic.disable()) // HTTP 기본 인증 비활성화
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // 세션 사용 안 함
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/swagger-resources/**",
                                "/swagger-ui.html",
                                "/webjars/**",
                                "/favicon.ico",
                                "/error",
                                "/actuator/health",
                                "/api/v1/auth/**",
                                "/api/v1/test/**"
                        ).permitAll()
                        .requestMatchers("/fan/**").hasRole("FAN")
                        .requestMatchers("/artist/**").hasRole("ARTIST")
                        .requestMatchers("/manager/**").hasRole("MANAGER")
                        .anyRequest().authenticated()) // 그 외 인증 필요
                .addFilterBefore(new JwtVerificationFilter(jwtTokenProvider, customUserDetailsService),
                        UsernamePasswordAuthenticationFilter.class); // JWT 필터 추가
        // JwtVerificationFilter에서 이미 인증객체를 저장했으므로 JwtVerificationFilter는 그냥 통과됨

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
