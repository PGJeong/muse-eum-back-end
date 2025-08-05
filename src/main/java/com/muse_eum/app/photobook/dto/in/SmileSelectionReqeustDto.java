package com.muse_eum.app.photobook.dto.in;

import com.muse_eum.app.common.domain.SmileSelection;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class SmileSelectionReqeustDto {
    public static SmileSelection toEntity(SmilePhotoRequestDto requestDto) {
        return SmileSelection.builder()
                .artistUuid(requestDto.getArtistUuid())
                .isSelected(false)
                .photobookId(requestDto.getPhotobookId())
                .build();
    }
}
