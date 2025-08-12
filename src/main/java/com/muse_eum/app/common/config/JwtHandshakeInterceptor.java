package com.muse_eum.app.common.config;

import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.auth.jwt.JwtTokenProvider;
import com.muse_eum.app.common.redis.dto.VideoSessionDto;
import com.muse_eum.app.common.redis.service.VideoSessionService;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

// WebSocket 핸드쉐이크 단계에서 SecurityContextHolder의 Authentication을 WebSocketSession에 저장
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtHandshakeInterceptor implements HandshakeInterceptor {
    private final JwtTokenProvider jwtTokenProvider;
    private final VideoSessionService videoSessionService;

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
        // WebSocket 핸드쉐이크 요청이 서블릿 요청인지 확인
        // 서블릿 요청: 톰캣/제티 같은 서블릿 컨테이너가 다루는 표준 HTTP 요청 객체
        if (!(request instanceof ServletServerHttpRequest sreq)) {
            log.error("[JwtHandshakeInterceptor] 세션 연결거부: 서블릿 요청이 아님");
            return false;
        }

        // 쿼리 파라미터 "?token="에서 토큰 꺼내기
        // (메모) WebSocket/SockJS에서 해더 붙이기가 안되어 어쩔 수 없이 이렇게 함... -> 나중에 쿠키로??
        String token = sreq.getServletRequest().getParameter("token");

        // 토큰이 없으면 연결 거부
        if (token == null || token.isBlank()) {
            log.error("[JwtHandshakeInterceptor] 세션 연결거부: 토큰이 존재하지 않음");
            return false;
        }

        // 토큰 유효성 검사
        if (!jwtTokenProvider.validateToken(token)) {
            log.error("[JwtHandshakeInterceptor] 세션 연결거부: 토큰이 유효하지 않음");
            return false;
        }

        // 토큰으로 Authentication 객체 생성 후 CustomUserDetails 꺼내기
        Authentication auth = jwtTokenProvider.getAuthentication(token);
        CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();

        // WebSocket 세션 attribute에 UUID 저장
        // JwtPrincipalHandshakeHandler에서 Principal로 만들어 STOMP 전 구간에서 사용자 이름으로 사용
        attributes.put("uuid", userDetails.getUuid());
        log.info("[JwtHandshakeInterceptor] 세션 연결성공");
        log.info("url: {}", request.getURI().getPath());
        log.info("uuid: {}", userDetails.getUuid());
        if (request.getURI().getPath().startsWith("/ws-audio")) { //stt인 경우에는 sessionId를 uri로 받기
            var queryParams = UriComponentsBuilder.fromUri(request.getURI()).build().getQueryParams();
            String sessionId = queryParams.getFirst("sessionId");
            log.info("sessionId: {}", sessionId);
            if (sessionId == null || sessionId.isBlank()) {
                return false;
            }

//            Optional<VideoSessionDto> sessionOpt = videoSessionService.getVideoSession(sessionId);
//            if (sessionOpt.isEmpty()) {
//                return false;
//            }
//            VideoSessionDto sessionDto = sessionOpt.get();
//
//            attributes.put("sessionId", sessionId);
//            attributes.put("eventId", sessionDto.getEventId());
//            attributes.put("artistUuid", sessionDto.getArtistUuid());
//            if (sessionDto.getCurrentFanUuid() != null) {
//                attributes.put("fanUuid", sessionDto.getCurrentFanUuid());
//            }

            attributes.put("sessionId", sessionId);
            attributes.put("eventId", 1L);
            attributes.put("artistUuid", "44444444-4444-4444-4444-444444444444");
            attributes.put("fanUuid", "72d21965-a5ce-4706-8655-43a2120a4324");
        }

        return true;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        // 핸드쉐이크 이후 추가 처리 없음
    }
}
