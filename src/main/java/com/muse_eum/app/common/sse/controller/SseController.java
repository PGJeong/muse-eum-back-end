package com.muse_eum.app.common.sse.controller;

import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.common.enums.UserType;
import com.muse_eum.app.common.sse.service.SseEmitterService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/sse")
public class SseController {
    private final SseEmitterService sseEmitterService;
    
    @Operation(summary = "SSE 구독 요청")
    @GetMapping(value = "/subscribe/events/{eventId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribe(@PathVariable Long eventId, @AuthenticationPrincipal CustomUserDetails user) {
        String userUuid = user.getUuid();
        UserType userType = user.getType();
        return sseEmitterService.subscribe(eventId, userUuid, userType);
    }

    // 클라이언트가 서버에게 "~~이벤트를 다른 클라이언트(구독 중인 클라이언트)에게 보내주세요" 라고 요청하는 기능
//    @PostMapping("/broadcast/{userUuid}")
//    public void broadcast(@AuthenticationPrincipal CustomUserDetails user, @RequestBody EventPayload eventPayload) {
//        String userUuid = user.getUuid();
//        sseEmitterService.broadcast(userUuid, eventPayload);
//    }

}
