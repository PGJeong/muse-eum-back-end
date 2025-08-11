package com.muse_eum.app.photobook.dto.out;

import com.muse_eum.app.common.domain.Photobook;
import com.muse_eum.app.photobook.vo.out.PhotobookResponseVo;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class PhotobookResponseDto {
    private Long photobookId;
    private Long eventId;
    private String eventName;
    private String imageUrl;
    private LocalDateTime startAt;

    public static PhotobookResponseVo toVo(PhotobookResponseDto dto) {
        return PhotobookResponseVo.builder()
                .photobookId(dto.photobookId)
                .eventId(dto.getEventId())
                .eventName(dto.eventName)
                .imageUrl(dto.imageUrl)
                .startAt(dto.startAt)
                .build();
    }

}
