package com.muse_eum.app.chat.config;

import java.security.Principal;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

// STOMP over WebSocket 설정
@Configuration
@RequiredArgsConstructor
@EnableWebSocketMessageBroker // STOMP 사용설정
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    private final JwtHandshakeInterceptor jwtHandshakeInterceptor;

    // 클라이언트가 연결할 STOMP 엔드포인트 등록
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // native WebSocket endpoint
        registry
                .addEndpoint("/ws-chat")    // WebSocket 핸드쉐이크 요청 접수 URL
                .addInterceptors(jwtHandshakeInterceptor) // HandshakeInterceptor 등록
                .setHandshakeHandler(new DefaultHandshakeHandler() { // DefaultHandshakeHandler 설정
                    @Override
                    protected Principal determineUser(ServerHttpRequest req,
                                                      WebSocketHandler handler,
                                                      Map<String, Object> attrs) {
                        return (Principal) attrs.get(
                                "auth"); // HandshakeInterceptor에서 저장한 Authentication을 WebSocket 세션의 Principal로 올림
                    }
                })
                .setAllowedOriginPatterns("*");     // CORS 모두 허용 (배포시 도메인 제한 필요)

        // SockJS fallback endpoint
        registry
                .addEndpoint("/ws-chat")    // WebSocket 핸드쉐이크 요청 접수 URL
                .addInterceptors(jwtHandshakeInterceptor) // HandshakeInterceptor 등록
                .setHandshakeHandler(new DefaultHandshakeHandler() { // DefaultHandshakeHandler 설정
                    @Override
                    protected Principal determineUser(ServerHttpRequest req,
                                                      WebSocketHandler handler,
                                                      Map<String, Object> attrs) {
                        return (Principal) attrs.get(
                                "auth"); // HandshakeInterceptor에서 저장한 Authentication을 WebSocket 세션의 Principal로 올림
                    }
                })
                .setAllowedOriginPatterns("*")     // CORS 모두 허용 (배포시 도메인 제한 필요)
                .withSockJS();                     // SockJS 폴백 활성화 (구형 브라우저 대응)

        // fallback: WebSocket 연결이 불가능할 때 대신 쓰는 대체 통신 수단 (Long Polling 등)
        // SockJS: WebSocket API를 흉내 내면서, 자동으로 폴백 방식을 적용해 주는 라이브러리
    }

    // 메시지 브로커 설정 (prefix 설정)
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // PUB: 클라이언트 -> 서버
        // 클라이언트가 @MessageMapping에 매핑된 서버 메서드로 메시지를 보낼 때 사용
        registry.setApplicationDestinationPrefixes("/app");

        // SUB: 서버 -> 다수 사용자 (브로드캐스트)
        registry.enableSimpleBroker("/topic");

        // 서버 -> 특정 사용자 (1:1)
        registry.setUserDestinationPrefix("/user");
    }
}
