package com.muse_eum.app.auth.dto.in;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ManagerSignupRequestDto {
    private String name;
    private String email;
    private String password;
    private String agencyName;
    private String groupName;
    private MultipartFile profileImg;
}
