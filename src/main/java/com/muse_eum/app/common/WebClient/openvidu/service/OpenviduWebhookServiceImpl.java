package com.muse_eum.app.common.WebClient.openvidu.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.muse_eum.app.common.WebClient.openvidu.dto.OpenViduWebhookDto;
import com.muse_eum.app.common.enums.UserType;
import com.muse_eum.app.common.redis.service.VideoSessionService;
import com.muse_eum.app.common.scheduler.VideoSessionScheduler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class OpenviduWebhookServiceImpl implements OpenViduWebhookService{
    private final VideoSessionService videoSessionService;
    private final ObjectMapper objectMapper;
    public VideoSessionScheduler videoSessionScheduler;

    /**
     * 참가자 세션 참가 webhook 받으면
     * @param payload
     */
    @Override
    public void handleParticipantJoin(OpenViduWebhookDto payload) {
        try {
            String serverData = payload.getConnection().getServerData();

            // serverData가 JSON 형태라면 파싱
            JsonNode dataNode = objectMapper.readTree(serverData);
            String serviceRole = dataNode.get("serviceRole").asText();

            if (serviceRole.equals(UserType.FAN.toString())) {
                String sessionId = payload.getSession().getCustomSessionId();
                String connectionId = payload.getConnection().getConnectionId();
                String fanUuid = dataNode.get("userUuid").asText();

                videoSessionService.updateVideoSessionStatusEnteredFan(sessionId, fanUuid, connectionId);
                log.info("[JOIN] {} → {}", fanUuid, sessionId);
                // 스케줄러 실행
//                videoSessionScheduler.scheduleCallTimeEnd( );
            }
        } catch (JsonProcessingException e) {
            log.error("Failed to parse serverData JSON: {}", e.getMessage());
        }

    }

    @Override
    public void handleParticipantLeft(OpenViduWebhookDto payload, Long eventId, String artistUuid) {

    }

    @Override
    public void handleSessionDestroyed(Long eventId, String artistUuid) {

    }
}
