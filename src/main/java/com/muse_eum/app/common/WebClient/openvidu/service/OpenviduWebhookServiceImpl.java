package com.muse_eum.app.common.WebClient.openvidu.service;

import com.muse_eum.app.common.WebClient.openvidu.dto.OpenViduWebhookDto;
import com.muse_eum.app.common.redis.service.VideoSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class OpenviduWebhookServiceImpl implements OpenViduWebhookService{
    private final VideoSessionService videoSessionService;
    private static final String ROLE_PUBLISHER = "PUBLISHER";

    /**
     * 참가자 세션 참가 webhook 받으면
     * @param payload
     */
    @Override
    public void handleParticipantJoin(OpenViduWebhookDto payload) {
//        String fanUuid = payload.getConnection().getServerData();
//        videoSessionService.updateVideoSessionStatusEnteredFan(eventId, artistUuid,);
        if(payload.getConnection().getRole().equals(ROLE_PUBLISHER)) {
            String sessionId = payload.getSession().getCustomSessionId();
            String connectionId = payload.getConnection().getConnectionId();
            String fanUuid = payload.getConnection().getServerData();

            videoSessionService.updateVideoSessionStatusEnteredFan(sessionId, fanUuid, connectionId);
            log.info("[JOIN] {} → {}", fanUuid, sessionId);
        }

    }

    @Override
    public void handleParticipantLeft(OpenViduWebhookDto payload, Long eventId, String artistUuid) {

    }

    @Override
    public void handleSessionDestroyed(Long eventId, String artistUuid) {

    }
}
