package com.muse_eum.app.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class UpdateFanAccountRequestDto {
    private String nickname;
    private String language;
    private String phone;
}
