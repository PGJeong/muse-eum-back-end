package com.muse_eum.app.common.sse.service;

import com.muse_eum.app.common.enums.UserType;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface SseEmitterService {
    SseEmitter subscribe(Long eventId, String userUuid, UserType userType);
//    public void broadcast(String userUuid, EventPayload eventPayload)
    public void sendNextArtistToken(Long eventId, String fanUuid, String token);
}
