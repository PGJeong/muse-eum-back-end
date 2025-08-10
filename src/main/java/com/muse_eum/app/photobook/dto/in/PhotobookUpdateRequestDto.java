package com.muse_eum.app.photobook.dto.in;

import com.muse_eum.app.common.domain.Photobook;
import java.time.LocalDateTime;
import java.util.Date;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PhotobookUpdateRequestDto {
    private Long id;
    private String fanUuid;
    private Long eventId;
    private String eventImageUrl;
    private LocalDateTime createdAt;

    public static PhotobookUpdateRequestDto toDto(Photobook photobook) {
        return PhotobookUpdateRequestDto.builder()
                .id(photobook.getId())
                .fanUuid(photobook.getFanUuid())
                .eventId(photobook.getEventId())
                .createdAt(photobook.getCreatedAt())
                .eventImageUrl(photobook.getEventImageUrl())
                .build();
    }

    public Photobook updateSelected() {
        return Photobook.builder()
                .id(id)
                .fanUuid(fanUuid)
                .eventImageUrl(eventImageUrl)
                .eventId(eventId)
                .createdAt(createdAt)
                .isSelected(true)
                .build();
    }
}
