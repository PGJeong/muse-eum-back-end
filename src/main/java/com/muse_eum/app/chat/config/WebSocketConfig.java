package com.muse_eum.app.chat.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

// STOMP over WebSocket 설정
@Configuration
@RequiredArgsConstructor
@EnableWebSocketMessageBroker // STOMP 사용설정
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    private final JwtHandshakeInterceptor jwtHandshakeInterceptor;
    private final JwtPrincipalHandshakeHandler jwtPrincipalHandshakeHandler;

    // 클라이언트가 연결할 STOMP 엔드포인트 등록
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry
                .addEndpoint("/ws-chat")    // WebSocket 핸드쉐이크 요청 접수 URL
                .setAllowedOriginPatterns("*")     // CORS 모두 허용 (배포시 도메인 제한 필요)
                .addInterceptors(jwtHandshakeInterceptor) // HandshakeInterceptor 등록
                .setHandshakeHandler(jwtPrincipalHandshakeHandler)
                .withSockJS();                     // SockJS 폴백 활성화 (구형 브라우저 대응)

        // fallback: WebSocket 연결이 불가능할 때 대신 쓰는 대체 통신 수단 (Long Polling 등)
        // SockJS: WebSocket API를 흉내 내면서, 자동으로 폴백 방식을 적용해 주는 라이브러리
    }

    // 메시지 브로커 설정 (prefix 설정)
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // 브로커 주소 (서버 -> 클라이언트)
        // SimpleBroker가 라우팅
        registry.enableSimpleBroker("/sub", "/queue");
        // 앱 주소 (클라이언트 -> 서버 @MessageMapping)
        registry.setApplicationDestinationPrefixes("/pub");
        // 개인 큐
        // 클라이언트는 /user/queue/... 구독
        registry.setUserDestinationPrefix("/user");
    }
}
