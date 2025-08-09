package com.muse_eum.app.event.dto.in;

import com.muse_eum.app.common.domain.EventFan;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class FanEventInfoRequestDto {
    private Long eventId;
    private String fanUuid;
    private int order;
    private String nickName;
    public static FanEventInfoRequestDto toDto (Long eventId, String fanUuid, int order, String nickName) {
        return FanEventInfoRequestDto.builder()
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
