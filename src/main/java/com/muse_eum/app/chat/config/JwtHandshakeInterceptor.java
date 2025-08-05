package com.muse_eum.app.chat.config;

import java.util.Map;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

// WebSocket 핸드쉐이크 단계에서 SecurityContextHolder의 Authentication을 WebSocketSession에 저장
@Component
public class JwtHandshakeInterceptor implements HandshakeInterceptor {

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {

        // Spring Security 필터체인에서 SecurityContextHolder에 저장한 Authentication 객체 꺼내기
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // auth가 없거나 익명 사용자라면
        if (auth == null
                || !auth.isAuthenticated()
                || auth instanceof AnonymousAuthenticationToken) {
            return false; // 연결 차단
        }

        // WebSocketSession attributes에 인증정보 저장
        attributes.put("auth", auth); // 이후 DefaultHandshakeHandler가 꺼내서 Principal로 등록
        return true;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        // 핸드쉐이크 이후 추가 처리 없음
    }
}
