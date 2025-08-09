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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/sse")
@Slf4j
public class SseController {
    private final SseEmitterService sseEmitterService;
    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider; // 이 부분 추가
    
    @Operation(summary = "SSE 구독 요청")
    @GetMapping(value = "/subscribe/events/{eventId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribe(@PathVariable Long eventId,
                                HttpServletRequest request

//            , @AuthenticationPrincipal CustomUserDetails user
    ) {
        // 인증 실패 시 바로 401 던지게 (HTML 반환 금지)
//        if (user == null) throw new BaseException(BaseResponseStatus.NO_ACCESS_AUTHORITY);
        String token = resolveTokenFromRequest(request);
        CustomUserDetails user = getUserDetailsFromToken(token);

//        SseEmitter emitter = new SseEmitter(0L);

        String userUuid = user.getUuid();
        UserType userType = user.getType();
        return sseEmitterService.subscribe(eventId, userUuid, userType);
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

    // 토큰에서 사용자 정보 추출하는 헬퍼 메서드
    private CustomUserDetails getUserDetailsFromToken(String token) {
        if (token == null) {
            return null;
        }
        try {
            // Claims에서 사용자 정보 추출
            Claims claims = jwtTokenProvider.getClaims(token);

            String uuid = claims.get("uuid", String.class);
            String roleStr = claims.get("role", String.class);
            UserType userType = UserType.valueOf(roleStr);

            // UUID로 사용자 조회
            User user = userRepository.findByUuid(uuid)
                    .orElse(null);

            if (user != null) {
                return new CustomUserDetails(user);
            }
        } catch (Exception e) {
            // 토큰 파싱 실패 시 null 반환
            log.error("[sse controller] 토큰 파싱 중 실패. ");
            throw new BaseException(BaseResponseStatus.NO_ACCESS_AUTHORITY);
        }
        return null;
    }

    // 클라이언트가 서버에게 "~~이벤트를 다른 클라이언트(구독 중인 클라이언트)에게 보내주세요" 라고 요청하는 기능
//    @PostMapping("/broadcast/{userUuid}")
//    public void broadcast(@AuthenticationPrincipal CustomUserDetails user, @RequestBody EventPayload eventPayload) {
//        String userUuid = user.getUuid();
//        sseEmitterService.broadcast(userUuid, eventPayload);
//    }



}
