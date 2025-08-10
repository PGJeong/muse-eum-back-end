package com.muse_eum.app.event.dto.in;

import com.muse_eum.app.common.domain.EventArtist;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class ArtistEventRequestDto {
    private String artistUuid;
    private int order;

    public static ArtistEventRequestDto toDto(String artistUuid, int order) {
        return ArtistEventRequestDto.builder()
                .artistUuid(artistUuid)
                .order(order)
                .build();
    }

    public EventArtist toEntity(Long eventId) {
        return EventArtist.builder()
                .artistUuid(artistUuid)
                .eventId(eventId)
                .artistOrder(order)
                .build();
    }
}
