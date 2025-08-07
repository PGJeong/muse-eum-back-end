package com.muse_eum.app.photobook.dto.in;

import com.muse_eum.app.common.domain.SmileSelection;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SmileSelectionUpdateDto {
    private Long id;
    private String artistUuid;
    private String finalImageUrl;
    private Long photobookId;
    private boolean isSelected;

    public static SmileSelectionUpdateDto toDto(SmileSelection smileSelection) {
        return SmileSelectionUpdateDto.builder()
                .id(smileSelection.getId())
                .artistUuid(smileSelection.getArtistUuid())
                .photobookId(smileSelection.getPhotobookId())
                .finalImageUrl(smileSelection.getFinalImageUrl())
                .isSelected(smileSelection.getIsSelected())
                .build();
    }

    public SmileSelection updateSelected() {
        return SmileSelection.builder()
                .id(id)
                .artistUuid(artistUuid)
                .photobookId(photobookId)
                .isSelected(true)
                .finalImageUrl(finalImageUrl)
                .build();
    }

    public SmileSelection updateImageUrl(String image) {
        return SmileSelection.builder()
                .id(id)
                .artistUuid(artistUuid)
                .photobookId(photobookId)
                .isSelected(isSelected)
                .finalImageUrl(image)
                .build();
    }
}
