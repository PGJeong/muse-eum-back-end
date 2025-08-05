package com.muse_eum.app.photobook.vo.out;

import com.muse_eum.app.common.enums.ImageType;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class LivePhotoResponseVo {
    private String artistUuid;
    private String artistName;
    private String imageUrl;
    private ImageType type;
}
