package com.muse_eum.app.event.dto.request;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EventRegistOrUpdateRequest {
    private String name;
    private String imageUrl;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private Integer breaktime;
    private Integer calltime;
    private String notice;
}
