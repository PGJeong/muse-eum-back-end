package com.muse_eum.app.stt.config;

import com.muse_eum.app.common.config.JwtHandshakeInterceptor;
import com.muse_eum.app.common.config.JwtPrincipalHandshakeHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.standard.ServletServerContainerFactoryBean;
@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class AudioWebSocketConfig implements WebSocketConfigurer {

    private final AudioWebSocketHandler audioWebSocketHandler;
    private final JwtHandshakeInterceptor jwtHandshakeInterceptor;
    private final JwtPrincipalHandshakeHandler jwtPrincipalHandshakeHandler;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(audioWebSocketHandler, "/ws-audio")
                .addInterceptors(jwtHandshakeInterceptor) // HandshakeInterceptor 등록
                .setHandshakeHandler(jwtPrincipalHandshakeHandler);
//                .setAllowedOrigins("*"); "https://i13e204.p.ssafy.io"
    }

    @Bean
    public ServletServerContainerFactoryBean webSocketContainer() {
        var c = new ServletServerContainerFactoryBean();
        c.setMaxBinaryMessageBufferSize(256 * 1024);  // 256KB
        c.setMaxTextMessageBufferSize(512 * 1024);    // 텍스트
        c.setMaxSessionIdleTimeout(300_000L);
        c.setAsyncSendTimeout(60_000L);
        return c;
    }

}
