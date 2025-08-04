//package com.muse_eum.app.common.config;
//
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.web.client.RestTemplate;
//import org.springframework.boot.web.client.RestTemplateBuilder;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.MediaType;
//
//import java.time.Duration;
//import java.util.Collections;
//import java.nio.charset.StandardCharsets;
//import java.util.Base64;
//
//
//@Configuration
//public class RestTemplateConfig {
//    @Value("${OPENVIDU_SECRET")
//    private String openviduSecret;
//
//    @Bean
//    public RestTemplate openviduRestTemplate() throws Exception {
//        // OpenVidu REST API는 기본적으로 'Basic' 인증을 사용합니다.
//        // openvidu-server-url과 openvidu-secret을 Base64로 인코딩하여 Authorization 헤더에 추가해야 합니다.
//        String authString = "OPENVIDUAPP:" + openviduSecret;
//        String encodedAuthString = Base64.getEncoder().encodeToString(authString.getBytes(StandardCharsets.UTF_8));
//
//        HttpHeaders headers = new HttpHeaders();
//        headers.set(HttpHeaders.AUTHORIZATION, "Basic " + encodedAuthString);
//        headers.set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
//        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
//
//        // RestTemplateBuilder를 사용하여 RestTemplate을 커스터마이징합니다.
//        return builder
//                .rootUri(openviduServerUrl) // OpenVidu 서버의 기본 URL을 설정합니다.
//                .setConnectTimeout(Duration.ofSeconds(5)) // 연결 타임아웃 5초
//                .setReadTimeout(Duration.ofSeconds(10)) // 읽기 타임아웃 10초
//                .defaultHeader(HttpHeaders.AUTHORIZATION, "Basic " + encodedAuthString)
//                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
//                .build();
//    }
//}
