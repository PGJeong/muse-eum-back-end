package com.muse_eum.app.auth.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ManagerSignupRequestDto {
    private String name;
    private String email;
    private String password;
    private String agencyName;
    private String groupName;
    private String profileImg;
}
