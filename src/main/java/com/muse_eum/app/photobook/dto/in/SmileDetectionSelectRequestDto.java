package com.muse_eum.app.photobook.dto.in;

import com.muse_eum.app.common.domain.SmileDetectionSelect;
import lombok.Builder;
import lombok.Getter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Builder
public class SmileDetectionSelectRequestDto {
    private Long photobookId;
    private String artistUuid;
    private MultipartFile image;

    public SmileDetectionSelect toEntity(String imageUrl) {
        return SmileDetectionSelect.builder()
                .photobookId(photobookId)
                .artistUuid(artistUuid)
                .imageUrl(imageUrl)
                .build();
    }
}
