package com.muse_eum.app.photobook.dto.in;

import com.muse_eum.app.common.domain.LivePhoto;
import com.muse_eum.app.common.enums.ImageType;
import lombok.Builder;
import lombok.Getter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Builder
public class LivePhotoRequestDto {
    private Long photobookId;
    private String artistUuid;
    private MultipartFile image;

    public LivePhoto toEntity(String imageUrl, ImageType imageType) {
        return LivePhoto.builder()
                .photobookId(photobookId)
                .artistUuid(artistUuid)
                .imageType(imageType)
                .imageUrl(imageUrl)
                .build();
    }
}
