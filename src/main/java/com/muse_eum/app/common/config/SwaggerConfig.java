package com.muse_eum.app.common.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.servers.Server;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@OpenAPIDefinition(
        info = @Info(title = "muse:eum API", version = "v1",
                description = "뮤즈이음 API 입니다",
                termsOfService = "http://swagger.io/terms/")

)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        scheme = "bearer"
)

@Configuration
@RequiredArgsConstructor
public class SwaggerConfig {
    private static final String BEARER_TOKEN_PREFIX = "bearer";

    //Authorize 버튼
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .addServersItem(new Server().url("/"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new io.swagger.v3.oas.models.security.SecurityScheme()
                                        .type(io.swagger.v3.oas.models.security.SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")))
                .addSecurityItem(new io.swagger.v3.oas.models.security.SecurityRequirement().addList("bearerAuth"));
    }

    @Bean
    public GroupedOpenApi photobookApi() {
        return GroupedOpenApi.builder()
                .group("Photobook API")                // Swagger UI에서 선택할 그룹명
                .pathsToMatch("/api/v1/photobooks/**")         // photobook 관련 API 경로 지정
                .build();
    }

    @Bean
    public GroupedOpenApi artistApi() {
        return GroupedOpenApi.builder()
                .group("artist API")                // Swagger UI에서 선택할 그룹명
                .pathsToMatch("/api/v1/artists/**")         // photobook 관련 API 경로 지정
                .build();
    }

    @Bean
    public GroupedOpenApi authApi() {
        return GroupedOpenApi.builder()
                .group("auth API")                // Swagger UI에서 선택할 그룹명
                .pathsToMatch("/api/v1/auth/**")         // photobook 관련 API 경로 지정
                .build();
    }

    @Bean
    public GroupedOpenApi eventApi() {
        return GroupedOpenApi.builder()
                .group("event API")                // Swagger UI에서 선택할 그룹명
                .pathsToMatch("/api/v1/events/**")         // photobook 관련 API 경로 지정
                .build();
    }

    @Bean
    public GroupedOpenApi reportApi() {
        return GroupedOpenApi.builder()
                .group("report API")                // Swagger UI에서 선택할 그룹명
                .pathsToMatch("/api/v1/reports/**")         // photobook 관련 API 경로 지정
                .build();
    }

    @Bean
    public GroupedOpenApi managerApi() {
        return GroupedOpenApi.builder()
                .group("manager API")                // Swagger UI에서 선택할 그룹명
                .pathsToMatch("/api/v1/managers/**")         // photobook 관련 API 경로 지정
                .build();
    }

    @Bean
    public GroupedOpenApi roomApi() {
        return GroupedOpenApi.builder()
                .group("room API")                // Swagger UI에서 선택할 그룹명
                .pathsToMatch("/api/v1/rooms/**")         // photobook 관련 API 경로 지정
                .build();
    }

    @Bean
    public GroupedOpenApi smtpApi() {
        return GroupedOpenApi.builder()
                .group("smtp API")                // Swagger UI에서 선택할 그룹명
                .pathsToMatch("/api/v1/smtp/**")         // photobook 관련 API 경로 지정
                .build();
    }
}
