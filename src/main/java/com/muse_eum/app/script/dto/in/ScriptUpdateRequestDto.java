package com.muse_eum.app.script.dto.in;

import com.muse_eum.app.common.domain.Script;
import lombok.*;

@Data
public class ScriptUpdateRequestDto {
    private String artistUuid;
    private String content;

    public Script toUpdate(Script script) {
        return Script.builder()
                .artistUuid(artistUuid)
                .build();
    }
}
