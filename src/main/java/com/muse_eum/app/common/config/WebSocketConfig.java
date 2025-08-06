package com.muse_eum.app.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    // 클라이언트가 연결할 STOMP 엔드포인트 등록
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry
                .addEndpoint("/ws-chat")    // WebSocket 핸드쉐이크 요청 접수 URL
                .setAllowedOriginPatterns("*")     // CORS 모두 허용 (필요시 도메인 제한)
                .withSockJS();                     // SockJS 폴백 활성화 (구형 브라우저 대응)

        // 폴백: WebSocket 연결이 불가능할 때 대신 쓰는 대체 통신 수단 (Long Polling 등)
        // SockJS = WebSocket API를 흉내 내면서, 자동으로 폴백 방식을 적용해 주는 라이브러리
    }

    // 메시지 브로커 설정 (prefix 설정)
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // “이 메시지는 내 애플리케이션( @MessageMapping )으로 라우팅하라”
        // /app 으로 시작하는 목적지를 클라이언트가 요청하면,
        // 스프링이 해당 메시지를 @MessageMapping이 붙은 컨트롤러 메소드로 라우팅
        registry.setApplicationDestinationPrefixes("/app");

        // “이 메시지는 내장 브로커(SimpleBroker)나 외부 브로커로 넘겨라”
        // SimpleBroker(내장 브로커) 활성화
        // /topic, /queue로 시작하는 목적지로 들어오는 메시지를 SimpleBroker가 구독자들에거 전달하도록 활성화
        registry.enableSimpleBroker("/topic", "/queue");
    }
}
