package com.muse_eum.app.stt.config;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("!test")
public class OpenAIConfig {
    @Bean
    public RequestInterceptor OpenAIRequestInterceptor(@Value("${openai-service.api-key}") String apiKey) {
        return template -> {
            template.header("Authorization", "Bearer " + apiKey);
            template.header("Accept", "application/json");
        };
    }

}
