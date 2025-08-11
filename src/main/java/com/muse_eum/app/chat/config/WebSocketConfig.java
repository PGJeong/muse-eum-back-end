package com.muse_eum.app.chat.config;

import com.muse_eum.app.common.config.JwtHandshakeInterceptor;
import com.muse_eum.app.common.config.JwtPrincipalHandshakeHandler;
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
                .setHandshakeHandler(jwtPrincipalHandshakeHandler) // HandshakeHandler 등록
                .withSockJS();                     // SockJS

        // fallback: WebSocket 연결이 불가능할 때 대신 쓰는 대체 통신 수단 (Long Polling 등)
    }

    // 메시지 브로커 설정 (prefix 설정)
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // 앱 주소 (클라이언트 -> 서버 @MessageMapping)
        registry.setApplicationDestinationPrefixes("/pub");

        // Broker destination: 브로커가 실제로 메시지를 라우팅할 수 있는 실제 목적지 접두사
        // "/sub" : 브로드캐스트
        // "/queue" : 개인 큐 (실제 목적지)
        registry.enableSimpleBroker("/sub", "/queue");

        // User destination: 클라이언트가 개인 큐들 구독할 때 쓰는 가상 접두사
        // "/user/queue/..." : 사용자가 보기 좋은 가상 경로
        // "/queue/..." : 브로커가 처리할 실제 경로
        // 클라이언트가 "/user/queue/ping"을 구독하면, 내부적으로 세션별 실제 목적지 "/queue/ping-user123..."에 대리 구독을 걸어줌
        registry.setUserDestinationPrefix("/user");

        // 브로드캐스트 (서버 -> 클라이언트) - 방을 구독한 모든 세션이 받음
        // 클라: SUBSCRIBE destination:/sub/chat.{roomId}
        // 서버: messaging.convertAndSend("/sub/chat."+roomId, payload)

        // 개인 큐 (서버 -> 클라이언트) - 특정 사용자만 받음
        // 클라: SUBSCRIBE destination:/user/queue/chat
        // 서버: messaging.convertAndSendToUser(userId, "/queue/chat", payload) // "/user"는 자동으로 붙여짐
    }
}
