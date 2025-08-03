package com.muse_eum.app.photobook.dto.out;

import com.muse_eum.app.common.domain.Photobook;
import com.muse_eum.app.photobook.vo.out.PhotobookResponseVo;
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

    public static PhotobookResponseDto toDTO(Photobook photobook, String eventName) {
        return PhotobookResponseDto.builder()
                .photobookId(photobook.getId())
                .eventId(photobook.getEventId())
                .eventName(eventName)
                .build();
    }

    public static PhotobookResponseVo toVo(List<PhotobookResponseDto> photobooks) {
        return PhotobookResponseVo.builder()
                .photobookList(photobooks)
                .totalCount(photobooks.size())
                .build();
    }
}
