package com.muse_eum.app.common.sse.service;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface SseEmitterService {
    SseEmitter subscribe(String userUuid);
//    public void broadcast(String userUuid, EventPayload eventPayload)
}
