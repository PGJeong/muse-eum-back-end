package com.muse_eum.app.photobook.dto.in;

import com.muse_eum.app.common.domain.LivePhoto;
import com.muse_eum.app.common.domain.Photobook;
import com.muse_eum.app.common.domain.SmileDetectionImage;
import com.muse_eum.app.common.enums.ImageType;
import lombok.Builder;
import lombok.Getter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Builder
public class SmilePhotoRequestDto {
    private Long photobookId;
    private String artistUuid;
    private MultipartFile image;

    public SmileDetectionImage toEntity(String imageUrl) {
        return SmileDetectionImage.builder()
                .photobookId(photobookId)
                .artistUuid(artistUuid)
                .imageUrl(imageUrl)
                .build();
    }
}
