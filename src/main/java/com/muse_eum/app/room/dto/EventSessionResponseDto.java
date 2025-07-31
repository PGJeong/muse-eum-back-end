package com.muse_eum.app.room.dto;

import com.muse_eum.app.common.domain.Event;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class EventSessionResponseDto {
    private Event event;
    private List<EventSessionDto> rooms;
}
