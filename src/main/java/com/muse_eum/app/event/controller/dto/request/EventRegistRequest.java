package com.muse_eum.app.event.controller.dto.request;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EventRegistRequest {
    private String name;
    private String imageUrl;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private Integer breaktime;
    private Integer calltime;
    private String notice;
}
