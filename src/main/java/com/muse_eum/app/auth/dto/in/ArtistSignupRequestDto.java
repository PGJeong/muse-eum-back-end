package com.muse_eum.app.auth.dto.in;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ArtistSignupRequestDto {
    @NotBlank
    private String name;

    @NotBlank
    @Email
    private String email;
    private MultipartFile profileImg;
}
