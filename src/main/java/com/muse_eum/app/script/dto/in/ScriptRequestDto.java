package com.muse_eum.app.script.dto.in;

import com.muse_eum.app.common.domain.Script;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class ScriptRequestDto {
    private Long eventId;
    private String artistUuid;
    private String fanUuid;

    public static ScriptRequestDto toDto(Long eventId, String artistUuid, String fanUuid) {
        return ScriptRequestDto.builder()
                .eventId(eventId)
                .fanUuid(fanUuid)
                .artistUuid(artistUuid)
                .build();
    }

    public Script toEntity() {
        return Script.builder()
                .eventId(eventId)
                .artistUuid(artistUuid)
                .fanUuid(fanUuid)
                .build();
    }
}
