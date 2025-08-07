package com.muse_eum.app.photobook.dto.out;

import com.muse_eum.app.common.domain.SmileSelection;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class SmilePhotoSelectedResponseDto {
    private String artistUuid;
    private boolean isSelected;

    public static SmilePhotoSelectedResponseDto toDto(SmileSelection smileSelection) {
        return SmilePhotoSelectedResponseDto.builder()
                .artistUuid(smileSelection.getArtistUuid())
                .isSelected(smileSelection.getIsSelected())
                .build();
    }
}
