package com.muse_eum.app.photobook.dto.out;

import com.muse_eum.app.common.domain.SmileSelection;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
@AllArgsConstructor
public class SmilePhotoFinalResponseDto {
    private String finalImageUrl;
    private String artistUuid;
    private String artistName;

}