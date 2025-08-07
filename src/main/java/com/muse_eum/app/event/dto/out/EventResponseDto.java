package com.muse_eum.app.event.dto.out;

import com.muse_eum.app.common.domain.Event;
import com.muse_eum.app.common.enums.EventStatus;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class EventResponseDto {
    private Long id;
    private String name;
    private String imageUrl;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private EventStatus status;

}
