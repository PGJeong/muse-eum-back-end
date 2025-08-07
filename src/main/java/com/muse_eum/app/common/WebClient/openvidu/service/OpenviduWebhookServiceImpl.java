package com.muse_eum.app.common.WebClient.openvidu.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.muse_eum.app.common.WebClient.openvidu.dto.OpenViduWebhookDto;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.enums.UserType;
import com.muse_eum.app.common.exception.BaseException;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.common.redis.dto.VideoSessionDto;
import com.muse_eum.app.common.redis.service.FanStatusService;
import com.muse_eum.app.common.redis.service.VideoSessionIdListService;
import com.muse_eum.app.common.redis.service.VideoSessionService;
import com.muse_eum.app.common.scheduler.VideoSessionScheduler;
import com.muse_eum.app.event.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class OpenviduWebhookServiceImpl implements OpenViduWebhookService{
    private final VideoSessionService videoSessionService;
    private final VideoSessionIdListService videoSessionIdListService;
    private final FanStatusService fanStatusService;
    private final ObjectMapper objectMapper;

    private final int DEFAILT_CALLTIME = 90;
    private final int DEFAILT_BREAKTIME = 10;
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

            // 참가한 사람이 팬이라면 스케줄러 실행
            if (serviceRole.equals(UserType.FAN.name())) {
                String sessionId = payload.getSession().getCustomSessionId();
                String connectionId = payload.getConnection().getConnectionId();
                String fanUuid = dataNode.get("userUuid").asText();

                // 비디으 세션 상태 변경
                videoSessionService.getVideoSession(sessionId).ifPresent(session -> {
                    Long eventId = session.getEventId();

                    videoSessionService.updateVideoSessionStatusEnteredFan(sessionId, fanUuid, connectionId);
                    // 팬 참여 상태 변경
                    ChangeFanStatusParticipantVideoSession(sessionId, fanUuid);
                    log.info("[JOIN] {} → {}", fanUuid, sessionId);
                    // 스케줄러 실행
                    videoSessionScheduler.scheduleCallTimeEnd(sessionId, DEFAILT_CALLTIME, DEFAILT_BREAKTIME);
                });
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

    private void ChangeFanStatusParticipantVideoSession(String sessionId, String fanUuid) {
        // 현재 비디오 세션 상태 가져오기
        Optional<VideoSessionDto> dto = videoSessionService.getVideoSession(sessionId);
        if(dto.isEmpty()) {
            log.error("해당 비디오 세션이 REDIS에 존재하지 않음, SessionID :{}", sessionId);
            throw new BaseException(BaseResponseStatus.NO_EXIST_SESSION);
        }

        VideoSessionDto sessionInfo = dto.get();

        // 다음 비디오 세션 상태 가져오기
        String listKey = RedisKeyGenerator.generateVideoSessionIdListKey(sessionInfo.getEventId());
        int currentVideoIdx = videoSessionIdListService.getIdxByVideoSessionKey(listKey, sessionId);
        if (currentVideoIdx == -1) {
            log.warn("현재 세션이 비디오 세션 리스트에 존재하지 않음 - sessionId={}, listKey={}", sessionId, listKey);
            throw new BaseException(BaseResponseStatus.REDIS_CONNECTION_ERROR);
        }
        String nextVideoSessionKey = videoSessionIdListService.getVideoSessionKeyByIdx(listKey, currentVideoIdx + 1);
        if(nextVideoSessionKey != null) {
            videoSessionService.getVideoSession(nextVideoSessionKey).ifPresent(
                    nextVideoSession -> {
                        fanStatusService.updateFanEnteredSession(fanUuid, sessionInfo.getArtistUuid(), sessionInfo.getArtistName(), nextVideoSession.getArtistUuid(), nextVideoSession.getArtistName());
                        log.info("팬 입장 후 팬 상태 수정 완료, fanUuid: {}, currentArtist: {}, nextArtist: {}", fanUuid, sessionInfo.getArtistName(), nextVideoSession.getArtistName());
                        }
            );
        } else {
            fanStatusService.updateFanEnteredSession(fanUuid, sessionInfo.getArtistUuid(), sessionInfo.getArtistName(), null, null);
            log.info("팬 입장 후 팬 상태 수정 완료, fanUuid: {}, currentArtist: {}, nextArtist: {}", fanUuid, sessionInfo.getArtistName(), "null");
        }
    }
}
