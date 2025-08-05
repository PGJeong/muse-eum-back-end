package com.muse_eum.app.photobook.dto.out;

import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class SmilePhotoResponseDto {
    private Long photobookId;
    private String artistUuid;
    private List<String> imageUrl;

    public static SmilePhotoResponseDto toDto(List<String> imageUrl, Long photobookId, String artistUuid) {
        return SmilePhotoResponseDto.builder()
                .photobookId(photobookId)
                .artistUuid(artistUuid)
                .imageUrl(imageUrl)
                .build();
    }
}
