package com.muse_eum.app.event.dto.in;

import com.muse_eum.app.common.domain.EventFan;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class FanEventRequestDto {
    private Long eventId;
    private String fanUuid;
    private int order;

    public static FanEventRequestDto toDto (
            Long eventId, String fanUuid, int order
    ) {
        return FanEventRequestDto.builder()
                .eventId(eventId)
                .fanUuid(fanUuid)
                .order(order)
                .build();
    }

    public EventFan toEntity () {
        return EventFan.builder()
                .eventId(eventId)
                .fanUuid(fanUuid)
                .fanOrder(order)
                .build();
    }
}
