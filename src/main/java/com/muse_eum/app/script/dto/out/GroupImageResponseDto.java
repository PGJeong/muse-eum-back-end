package com.muse_eum.app.script.dto.out;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class GroupImageResponseDto {
    private String artistUuid;
    private String imageUrl;
}
