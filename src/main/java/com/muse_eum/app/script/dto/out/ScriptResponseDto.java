package com.muse_eum.app.script.dto.out;

import com.muse_eum.app.common.domain.Script;
import com.muse_eum.app.script.vo.out.ScriptResponseVo;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ScriptResponseDto {
    private String artistUuid;
    private String content;

    public static ScriptResponseDto toDto(Script script) {
        return ScriptResponseDto.builder()
                .artistUuid(script.getArtistUuid())
                .content(script.getContent())
                .build();
    }

    public ScriptResponseVo toVo() {
        return ScriptResponseVo.builder()
                .artistUuid(artistUuid)
                .content(content)
                .build();
    }
}
