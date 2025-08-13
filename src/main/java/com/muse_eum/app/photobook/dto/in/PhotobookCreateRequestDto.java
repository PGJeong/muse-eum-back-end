package com.muse_eum.app.photobook.dto.in;

import com.muse_eum.app.common.domain.Photobook;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class PhotobookCreateRequestDto {
    public static Photobook toEntity(Long eventId, String uuid, String imageUrl) {
        return Photobook.builder()
                .fanUuid(uuid)
                .eventId(eventId)
                .eventImageUrl(imageUrl)
                .isSelected(false)
                .build();
    }
}
