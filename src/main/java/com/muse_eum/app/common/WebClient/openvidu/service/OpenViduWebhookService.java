package com.muse_eum.app.common.WebClient.openvidu.service;

import com.muse_eum.app.common.WebClient.openvidu.dto.OpenViduWebhookDto;

public interface OpenViduWebhookService {
    public void handleParticipantJoin(OpenViduWebhookDto payload);// participantJoin

    public void handleParticipantLeft(OpenViduWebhookDto payload, Long eventId, String artistUuid); // particitLeft

    public void handleSessionDestroyed(Long eventId, String artistUuid); // sessionDestroyed
}
