package com.muse_eum.app.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Getter
@AllArgsConstructor
@Builder
public class LoginResponse {
    private String accessToken;

    @JsonIgnore // 응답 본문에 포함되지 않도록 직렬화 무시
    private String refreshToken;
}
