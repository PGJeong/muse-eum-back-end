package com.muse_eum.app.auth.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class FanSignupRequest {
    private String name;
    private String email;
    private String password; // 평문 비밀번호 (나중에 해싱 필요)
    private String nickname;
    private String language;
    private String phone;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthDate;
}
