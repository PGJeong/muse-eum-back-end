package com.muse_eum.app.event.dto.in;

import com.muse_eum.app.common.domain.EventArtist;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class ArtistEventRequestDto {
    private String artistUuid;
    private int order;

    public EventArtist toEntity(Long eventId) {
        return EventArtist.builder()
                .artistUuid(artistUuid)
                .eventId(eventId)
                .artistOrder(order)
                .build();
    }
}
