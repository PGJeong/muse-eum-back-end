package com.muse_eum.app.auth.dto.in;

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
