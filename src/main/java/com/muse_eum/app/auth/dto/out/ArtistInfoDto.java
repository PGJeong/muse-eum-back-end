package com.muse_eum.app.auth.dto.out;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ArtistInfoDto {
    private String uuid;
    private String name;
    private String email;
    private String profileImg;
}
