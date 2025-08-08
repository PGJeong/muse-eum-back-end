package com.muse_eum.app.common.sse.dto;

import com.muse_eum.app.common.enums.UserType;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Data
@AllArgsConstructor
public class EmitterWrapper {
    private SseEmitter emitter;
    private UserType userType;
}