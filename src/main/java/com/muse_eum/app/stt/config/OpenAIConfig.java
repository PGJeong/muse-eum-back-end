package com.muse_eum.app.stt.config;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// OpenFeign 호출에 공통 헤더(Authorization: Bearer {apiKey}, Accept: application/json)를 주입
@Configuration
public class OpenAIConfig {
    // RequestInterceptor: 모든 Feign 요청 전처리 훅
    @Bean
    public RequestInterceptor OpenAIRequestInterceptor(@Value("${openai-service.api-key}") String apiKey) {
        return template -> {
            template.header("Authorization", "Bearer " + apiKey);
            template.header("Accept", "application/json");
        };
    }
}
