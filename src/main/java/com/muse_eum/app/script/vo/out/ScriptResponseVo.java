package com.muse_eum.app.script.vo.out;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ScriptResponseVo {
    private String artistUuid;
    private String content;
}
