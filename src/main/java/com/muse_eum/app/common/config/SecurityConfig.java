package com.muse_eum.app.common.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.muse_eum.app.auth.jwt.JwtTokenProvider;
import com.muse_eum.app.auth.jwt.JwtVerificationFilter;
import com.muse_eum.app.auth.service.CustomUserDetailsService;
import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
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
                // WebConfig는 DispatcherServlet 단계에서만 적용, Spring Security 필터 체인을 먼저 거치게 되므로 여기서도 적용해야
                .cors(cors -> cors.configurationSource(request -> {
                    // WebConfig 설정을 그대로 적용
                    var config = new org.springframework.web.cors.CorsConfiguration();
                    config.setAllowedOrigins(List.of(
                            "http://127.0.0.1:5500",
                            "http://localhost:5173",
                            "https://i13e204.p.ssafy.io",
                            "https://museeum-test-server-20250810.loca.lt"
                    ));
                    config.setAllowedMethods(List.of("*"));
                    config.setAllowedHeaders(List.of("*"));
                    config.setAllowCredentials(true);
                    return config;
                }))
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
                                "/api/v1/test/**",
                                "/api/v1/events",
                                "/ws-chat/**",
                                "/ws-audio/**",
                                "/api/v1/events/{eventId}",
                                "/api/v1/events/{eventId}/artists",
                                "/api/v1/sse/**",
                                "/api/v1/performance-test/**",
                                "/openvidu-webhook/**"
                        ).permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll() // Preflight 허용(OPTIONS 요청 허용)
                        .requestMatchers("/fan/**").hasRole("FAN")
                        .requestMatchers("/artist/**").hasRole("ARTIST")
                        .requestMatchers("/manager/**").hasRole("MANAGER")
                        .anyRequest().authenticated()) // 그 외 인증 필요
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((request, response, authException) -> { // 인증 실패 시 (로그인 필요)
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write(new ObjectMapper().writeValueAsString(
                                    new BaseResponse<>(BaseResponseStatus.NO_ACCESS_AUTHORITY)
                            ));
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> { // 인가 실패 시 (권한이 없는 경우)
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write(new ObjectMapper().writeValueAsString(
                                    new BaseResponse<>(BaseResponseStatus.NO_ACCESS_AUTHORITY)
                            ));
                        })
                )
                .addFilterBefore(new JwtVerificationFilter(jwtTokenProvider),
                        UsernamePasswordAuthenticationFilter.class); // JWT 필터 추가
        // JwtVerificationFilter에서 이미 인증객체를 저장했으므로 UsernamePasswordAuthenticationFilter는 그냥 통과됨

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
