package com.muse_eum.app.photobook.dto.out;

import com.muse_eum.app.common.enums.ImageType;
import com.muse_eum.app.photobook.vo.out.LivePhotoResponseVo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class LivePhotoResponseDto {
    private String artistUuid;
    private String artistName;
    private String imageUrl;
    private ImageType type;

    public LivePhotoResponseVo toVo() {
        return LivePhotoResponseVo.builder()
                .artistUuid(artistUuid)
                .artistName(artistName)
                .imageUrl(imageUrl)
                .type(type)
                .build();
    }
}
