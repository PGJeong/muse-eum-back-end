package com.muse_eum.app.script.dto.request;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ScriptUpdateRequest {
    private String artistUuid;
    private String content;
}
