package com.muse_eum.app.event.dto.out;

import com.muse_eum.app.common.domain.Event;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class EventInfoResponseDto {
    private String managerUuid;
    private String name;
    private String imageUrl;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private int calltime;
    private int breaktime;
    private String description;

    public static EventInfoResponseDto toDto(Event event) {
        return EventInfoResponseDto.builder()
                .managerUuid(event.getManagerUuid())
                .name(event.getName())
                .imageUrl(event.getImageUrl())
                .startAt(event.getStartAt())
                .endAt(event.getEndAt())
                .calltime(event.getCalltime())
                .breaktime(event.getBreaktime())
                .description(event.getDescription())
                .build();
    }
}
