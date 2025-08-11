package com.muse_eum.app.common.config;

import com.muse_eum.app.stt.handler.AudioWebSocketHandler;
import java.security.Principal;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.standard.ServletServerContainerFactoryBean;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class AudioWebSocketConfig implements WebSocketConfigurer {

    private final AudioWebSocketHandler audioWebSocketHandler;
    private final JwtHandshakeInterceptor jwtHandshakeInterceptor;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(audioWebSocketHandler, "/ws-audio")
                .addInterceptors(jwtHandshakeInterceptor)
                .setHandshakeHandler(new DefaultHandshakeHandler() {
                    @Override
                    protected Principal determineUser(ServerHttpRequest request, WebSocketHandler handler,
                                                      Map<String, Object> attrs) {
                        Object authObj = attrs.get("auth");
                        if (authObj instanceof Authentication auth && auth.isAuthenticated()
                            && !(auth instanceof AnonymousAuthenticationToken)) {
                            //Authentication 타입인지 확인, 실제로 인증된 상태인지 확인, 익명 사용자 제외
                            return auth;
                        }
                        return null;
                    }

                })
                .setAllowedOrigins("*"); //"https://i13e204.p.ssafy.io"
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
