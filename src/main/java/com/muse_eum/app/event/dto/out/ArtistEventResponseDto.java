package com.muse_eum.app.event.dto.out;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class ArtistEventResponseDto {
    private String artistUuid;
    private String artistName;
    private String profileImageUrl;
    private int order;

}
