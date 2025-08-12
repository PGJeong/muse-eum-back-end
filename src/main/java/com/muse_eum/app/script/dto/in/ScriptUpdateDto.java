package com.muse_eum.app.script.dto.in;

import com.muse_eum.app.common.domain.Script;
import lombok.*;

@Data
public class ScriptUpdateDto {
    private String artistUuid;
    private String content;

    public Script toUpdate(Script script) {
        return Script.builder()
                .id(script.getId())
                .eventId(script.getEventId())
                .artistUuid(artistUuid)
                .fanUuid(script.getFanUuid())
                .content(content)
                .createdAt(script.getCreatedAt())
                .updatedAt(script.getUpdatedAt())
                .build();
    }
}
