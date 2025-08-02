package com.muse_eum.app.event.dto.request;

import lombok.*;

import java.time.LocalDateTime;

@Data
public class EventRegistOrUpdateRequestDto {
    private String name;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private Integer breaktime;
    private Integer calltime;
    private String notice;
    private String description;
}
