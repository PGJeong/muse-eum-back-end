package com.muse_eum.app.common.config;

import java.security.Principal;
import java.util.Map;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

@Component
public class JwtPrincipalHandshakeHandler extends DefaultHandshakeHandler {
    // 핸드쉐이크 과정에서 이 소켓 세션의 사용자(Principal)를 결정하는 훅
    @Override
    protected Principal determineUser(ServerHttpRequest request, WebSocketHandler wsHandler,
                                      Map<String, Object> attributes) {
        // JwtHandshakeInterceptor가 WebSocket 세션 attribute에 저장한 UUID를 Principal 객체로 저장
        // 이후 STOMP 컨트롤러에서 principal.getName()으로 UUID를 꺼낼 수 있음
        String uuid = (String) attributes.get("uuid");
        return new Principal() {
            @Override
            public String getName() {
                return uuid;
            }
        };
    }
}
