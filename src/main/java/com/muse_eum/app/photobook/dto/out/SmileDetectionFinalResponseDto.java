package com.muse_eum.app.photobook.dto.out;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
@AllArgsConstructor
public class SmileDetectionFinalResponseDto {
    private String finalImageUrl;
    private String artistUuid;
    private String artistName;

}