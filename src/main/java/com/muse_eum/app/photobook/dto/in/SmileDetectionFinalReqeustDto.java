package com.muse_eum.app.photobook.dto.in;

import com.muse_eum.app.common.domain.SmileDetectionFinal;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class SmileDetectionFinalReqeustDto {
    private String artistUuid;
    private Long photobookId;

    public static SmileDetectionFinalReqeustDto toDto(String artistUuid, Long photobookId) {
        return SmileDetectionFinalReqeustDto.builder()
                .artistUuid(artistUuid)
                .photobookId(photobookId)
                .build();
    }

    public SmileDetectionFinal toEntity() {
        return SmileDetectionFinal.builder()
                .artistUuid(artistUuid)
                .photobookId(photobookId)
                .build();
    }
}
