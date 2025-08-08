package com.muse_eum.app.script.dto.out;

import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ScriptListResponseDto {
    private String eventName;
    private List<ScriptResponseDto> scripts;

    public static ScriptListResponseDto toDto(String eventName, List<ScriptResponseDto> scripts) {
        return ScriptListResponseDto.builder()
                .eventName(eventName)
                .scripts(scripts)
                .build();
    }

    public ScriptListResponseDto toVo(String eventName, List<ScriptResponseDto> list) {
        return ScriptListResponseDto.builder()
                .eventName(eventName)
                .scripts(list)
                .build();
    }
}
