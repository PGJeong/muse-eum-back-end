package com.muse_eum.app.photobook.dto.in;

import com.muse_eum.app.common.domain.SmileDetectionFinal;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SmileDetectionFinalUpdateDto {
    private Long id;
    private String artistUuid;
    private String finalImageUrl;
    private Long photobookId;
    private boolean isSelected;

    public static SmileDetectionFinalUpdateDto toDto(SmileDetectionFinal smileDetectionFinal) {
        return SmileDetectionFinalUpdateDto.builder()
                .id(smileDetectionFinal.getId())
                .artistUuid(smileDetectionFinal.getArtistUuid())
                .photobookId(smileDetectionFinal.getPhotobookId())
                .finalImageUrl(smileDetectionFinal.getFinalImageUrl())
                .build();
    }

    public SmileDetectionFinal updateImageUrl(String image) {
        return SmileDetectionFinal.builder()
                .id(id)
                .artistUuid(artistUuid)
                .photobookId(photobookId)
                .finalImageUrl(image)
                .build();
    }
}
