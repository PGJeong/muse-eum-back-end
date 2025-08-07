package com.muse_eum.app.event.dto.in;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class EventUpdateRequestDto {
    private String name;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private Integer breakTime;
    private Integer callTime;
    private String notice;
    private String description;
}
