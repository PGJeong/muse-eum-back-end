package com.muse_eum.app.common.WebClient;

import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.util.InsecureTrustManagerFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.netty.http.client.HttpClient;

import javax.net.ssl.SSLException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@RequiredArgsConstructor
@Configuration
public class WebClientConfig {

    @Value("${openvidu.url}")
    private final String openviduUrl;

    @Value("${openvidu.secret")
    private final String openviduSecret;

    private final String baseUrl = openviduUrl + "/openvidu/api";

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


        return WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeaders(header ->
                        header.setBasicAuth("OPENVIDUAPP", openviduSecret, StandardCharsets.UTF_8))
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                //.exchangeStrategies(ExchangeStrategies.builder()
                //      .codecs(c -> c.defaultCodecs().maxInMemorySize(16 * 1024 * 1024))
                //      .build())           // ⇐ 녹화 메타데이터가 아주 클 때만 주석 해제
                .build();
    }

    /* ───── 프로필별 HttpClient ───── */

    /** 운영·스테이징: 정상 TLS 검증 */
    @Bean
    @Profile("prod")
    public HttpClient prodHttpClient() {
        return HttpClient.create()
                .responseTimeout(Duration.ofSeconds(5));
    }

    /** 로컬·dev: self-signed 인증서 허용 */
    @Bean
    @Profile("!prod")           // prod 외 모든 프로필
    public HttpClient devHttpClient() {
        SslContext sslCtx;
        try {
            sslCtx = SslContextBuilder.forClient()
                    .trustManager(InsecureTrustManagerFactory.INSTANCE) // self-signed 허용
                    .build();
        } catch (SSLException e) {
            throw new IllegalStateException("Failed to create SSL context for dev", e);
        }

        return HttpClient.create()
                .secure(ssl -> ssl.sslContext(sslCtx))
                .responseTimeout(Duration.ofSeconds(5));
    }

}
