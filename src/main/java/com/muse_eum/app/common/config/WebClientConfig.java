package com.muse_eum.app.common.config;

import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.util.InsecureTrustManagerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.netty.http.client.HttpClient;

import javax.net.ssl.SSLException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;


@Configuration
public class WebClientConfig {

    @Value("${openvidu.url}")
    private String openviduUrl;

    @Value("${openvidu.secret}")
    private String openviduSecret;

    @Value("${openvidu.call_user}")
    private String openviduUsername;

    @Bean
    public WebClient openviduWebClient(HttpClient httpClient  ) {

//        SslContext sslCtx = SslContextBuilder.forClient()
//                .trustManager(InsecureTrustManagerFactory.INSTANCE) // 운영에서는 제거!
//                .build();
//
//        HttpClient httpClient = HttpClient.create()
//                // 개발 환경용: 자체 서명( self-signed ) SSL 허용
//                .secure(sslSpec -> sslSpec.sslContext(sslCtx))
//                // 커넥션·응답 타임아웃
//                .responseTimeout(Duration.ofSeconds(5));
//        String auth = "OPENVIDUAPP:" + openviduSecret;
//        String encodedAuth = "Basic " + java.util.Base64.getEncoder().encodeToString(auth.getBytes());


        return WebClient.builder()
                .baseUrl(openviduUrl + "/openvidu/api")
                .defaultHeaders(header -> {
                    header.setBasicAuth(openviduUsername, openviduSecret);
                    // Content-Type 헤더를 application/json으로 명시적으로 설정
                    header.set(HttpHeaders.CONTENT_TYPE, "application/json");
                })
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .exchangeStrategies(exchangeStrategies ->
                        exchangeStrategies.codecs(configurer ->
                                configurer.defaultCodecs().maxInMemorySize(100 * 1024 * 1024))) // 100MB로 상향
                .build();
    }

    /* ───── 프로필별 HttpClient ───── */

    /** Production/Staging: Normal TLS verification */
    @Bean
    @Profile("prod")
    public HttpClient prodHttpClient() {
        return HttpClient.create()
                .responseTimeout(Duration.ofSeconds(15));
    }

    /** Local/Dev: Allow self-signed certificates */
    @Bean
    @Profile("!prod")           // All profiles except 'prod'
    public HttpClient devHttpClient() {
        SslContext sslCtx;
        try {
            // Allow self-signed certificates by trusting an insecure trust manager
            sslCtx = SslContextBuilder.forClient()
                    .trustManager(InsecureTrustManagerFactory.INSTANCE)
                    .build();
        } catch (SSLException e) {
            throw new IllegalStateException("Failed to create SSL context for dev environment", e);
        }

        return HttpClient.create()
                .secure(ssl -> ssl.sslContext(sslCtx)) // Apply the insecure SSL context
                .responseTimeout(Duration.ofSeconds(5));
    }

}
