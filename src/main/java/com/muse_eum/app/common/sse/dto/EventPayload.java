package com.muse_eum.app.common.sse.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.muse_eum.app.common.enums.SseEventType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL) // null 필드는 직렬화에서 제외
public class EventPayload {
    private final SseEventType type;
    private final Object data;
    private final String message;
    private final LocalDateTime timestamp;
}


