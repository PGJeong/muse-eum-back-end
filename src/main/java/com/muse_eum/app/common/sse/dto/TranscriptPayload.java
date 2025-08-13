package com.muse_eum.app.common.sse.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.muse_eum.app.common.enums.SseEventType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TranscriptPayload {
    private final SseEventType type;
    private final String targetUuid;
    private final String subtitle;
}
