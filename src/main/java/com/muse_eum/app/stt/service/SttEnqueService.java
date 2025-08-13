package com.muse_eum.app.stt.service;

public interface SttEnqueService {
    void enque(
            String speakerUuid,
            String sessionId,
            Long eventId,
            String artistUuid,
            String fanUuid,
            byte[] audio
    );
}
