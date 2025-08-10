package com.muse_eum.app.script.vo.out;

import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ScriptListResponseVo {
    private String eventName;
    private List<ScriptResponseVo> scripts;

    public static ScriptListResponseVo toVo(String eventName, List<ScriptResponseVo> list) {
        return ScriptListResponseVo.builder()
                .eventName(eventName)
                .scripts(list)
                .build();
    }
}
