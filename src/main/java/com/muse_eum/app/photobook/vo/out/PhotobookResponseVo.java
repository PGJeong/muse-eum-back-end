package com.muse_eum.app.photobook.vo.out;

import com.muse_eum.app.photobook.dto.out.PhotobookResponseDto;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class PhotobookResponseVo {
    private Long photobookId;
    private Long eventId;
    private String eventName;
    private String imageUrl;
    private LocalDateTime startAt;

}
