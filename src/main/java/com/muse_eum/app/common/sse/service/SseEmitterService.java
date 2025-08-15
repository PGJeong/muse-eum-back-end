package com.muse_eum.app.common.sse.service;

import com.muse_eum.app.common.enums.UserType;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface SseEmitterService {
    public SseEmitter subscribe(Long eventId, String userUuid, UserType userType, HttpServletResponse response);
    //    public void broadcast(String userUuid, EventPayload eventPayload)
    public void sendEventEnd(Long eventId, String fanUuid); 
    public void sendNextArtistToken(Long eventId, String fanUuid, String token);
    void sendTranscriptToUser(Long eventId, String receiverUuid, String message);
    void sendArtistEventEnd(Long eventId, String artistUuid);
}
