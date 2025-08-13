package com.muse_eum.app.stt.dto;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class SessionRequestDto {
    Long eventId;
    String artistUuid;
    String fanUuid;

    public SessionRequestDto toDto(Long eventId, String artistUuid, String fanUuid) {
        return SessionRequestDto.builder()
                .eventId(eventId)
                .artistUuid(artistUuid)
                .fanUuid(fanUuid)
                .build();
    }

}
