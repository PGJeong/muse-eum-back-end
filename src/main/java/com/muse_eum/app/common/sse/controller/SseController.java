package com.muse_eum.app.common.sse.controller;

import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.auth.jwt.JwtTokenProvider;
import com.muse_eum.app.auth.repository.UserRepository;
import com.muse_eum.app.auth.service.AuthService;
import com.muse_eum.app.auth.service.CustomUserDetailsService;
import com.muse_eum.app.common.domain.User;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.enums.UserType;
import com.muse_eum.app.common.exception.BaseException;
import com.muse_eum.app.common.sse.service.SseEmitterService;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Enumeration;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/sse")
@Slf4j
public class SseController {
    private final SseEmitterService sseEmitterService;
    private final JwtTokenProvider jwtTokenProvider;

    @Operation(summary = "SSE 구독 요청")
    @GetMapping(value = "/subscribe/events/{eventId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribe(@PathVariable Long eventId,
                                HttpServletRequest request,
                                HttpServletResponse response) {
        String token = resolveTokenFromRequest(request);
        // 🔥 모든 헤더 로깅
//        log.info("=== 요청 헤더 분석 ===");
//        log.info("Remote Addr: {}", request.getRemoteAddr());
//        log.info("Remote Host: {}", request.getRemoteHost());
//        log.info("Request URL: {}", request.getRequestURL());

//        Enumeration<String> headerNames = request.getHeaderNames();
//        while (headerNames.hasMoreElements()) {
//            String headerName = headerNames.nextElement();
//            String headerValue = request.getHeader(headerName);
//            log.info("Header: {} = {}", headerName, headerValue);
//        }
//        log.info("========================");

        // 🔥 핵심 개선: DB 조회 없이 토큰에서 직접 정보 추출
        String userUuid = extractUuidFromToken(token);
        UserType userType = extractUserTypeFromToken(token);

        return sseEmitterService.subscribe(eventId, userUuid, userType, response);
    }

    private String resolveTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        } else {
            log.error("[sse controller] 토큰 파싱 중 실패. ");
            throw new BaseException(BaseResponseStatus.NO_ACCESS_AUTHORITY);
        }
    }

    // DB 조회 없이 토큰에서 UUID 추출
    private String extractUuidFromToken(String token) {
        if (token == null) {
            throw new BaseException(BaseResponseStatus.NO_ACCESS_AUTHORITY);
        }

        try {
            Claims claims = jwtTokenProvider.getClaims(token);
            String uuid = claims.get("uuid", String.class);

            if (uuid == null) {
                throw new BaseException(BaseResponseStatus.NO_ACCESS_AUTHORITY);
            }

            return uuid;
        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            log.error("[sse controller] 토큰에서 UUID 추출 실패: {}", e.getMessage());
            throw new BaseException(BaseResponseStatus.NO_ACCESS_AUTHORITY);
        }
    }

    // DB 조회 없이 토큰에서 UserType 추출
    private UserType extractUserTypeFromToken(String token) {
        try {
            Claims claims = jwtTokenProvider.getClaims(token);
            String roleStr = claims.get("role", String.class);

            if (roleStr == null) {
                throw new BaseException(BaseResponseStatus.NO_ACCESS_AUTHORITY);
            }

            return UserType.valueOf(roleStr);
        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            log.error("[sse controller] 토큰에서 UserType 추출 실패: {}", e.getMessage());
            throw new BaseException(BaseResponseStatus.NO_ACCESS_AUTHORITY);
        }
    }
}