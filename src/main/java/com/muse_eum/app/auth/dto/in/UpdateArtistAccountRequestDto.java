package com.muse_eum.app.auth.dto.in;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@AllArgsConstructor
public class UpdateArtistAccountRequestDto {
    private String name;
    private MultipartFile profileImg;
}
