package com.muse_eum.app.auth.dto;

import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ArtistListResponseDto {
    private String agencyName;
    private String groupName;
    private List<ArtistInfoDto> content;
}
