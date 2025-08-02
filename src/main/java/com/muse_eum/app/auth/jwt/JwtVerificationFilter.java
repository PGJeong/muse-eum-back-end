package com.muse_eum.app.auth.jwt;

import com.muse_eum.app.auth.service.CustomUserDetailsService;
import com.muse_eum.app.common.enums.UserType;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

@RequiredArgsConstructor
public class JwtVerificationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final CustomUserDetailsService customUserDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // 1. Authorization 헤더에서 토큰 추출 ("Bearer " 삭제)
        String bearerToken = request.getHeader("Authorization");
        String token = null;
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            token = bearerToken.substring(7);
        }

        // 2. 토큰 유효성 검사
        if (token != null && jwtTokenProvider.validateToken(token)) {
            // 3. Claims에서 uuid, role 추출
            Claims claims = jwtTokenProvider.getClaims(token);
            String uuid = claims.get("uuid", String.class);
            String role = claims.get("role", String.class);

            try {
                UserType userType = UserType.valueOf(role);

                // 4. 인증 객체 생성 후 SecurityContextHolder에 등록

                /*
                UsernamePasswordAuthenticationToken: Spring Security가 사용자의 인증 정보를 담는 기본 객체
                - principal :	사용자 식별자 (우리는 uuid)
                - credentials :	비밀번호 (우리는 필요X)
                - authorities :	권한 목록 (예: [ROLE_FAN])
                 */

                UserDetails userDetails = customUserDetailsService.loadUserByUuid(uuid); // CustomUserDetails

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userDetails, null,
                                jwtTokenProvider.getAuthorities(userType));

                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication); // SecurityContextHolder에 등록
            } catch (IllegalArgumentException e) {
                // 유효하지 않은 UserType 문자열이 Claims에 있을 경우
                SecurityContextHolder.clearContext();
            }
        }

        // 다음 필터로 요청 전달
        filterChain.doFilter(request, response);
    }
}
