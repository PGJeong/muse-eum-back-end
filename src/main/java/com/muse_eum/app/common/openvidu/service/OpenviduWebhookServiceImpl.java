package com.muse_eum.app.common.openvidu.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.muse_eum.app.common.openvidu.OpenViduClient;
import com.muse_eum.app.common.openvidu.dto.OpenViduWebhookDto;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.enums.UserType;
import com.muse_eum.app.common.exception.BaseException;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.common.redis.dto.VideoSessionDto;
import com.muse_eum.app.common.redis.service.*;
import com.muse_eum.app.common.scheduler.VideoSessionScheduler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class OpenviduWebhookServiceImpl implements OpenViduWebhookService{
//    private final OpenViduClient openViduClient;
    private final VideoSessionService videoSessionService;
    private final VideoSessionIdListService videoSessionIdListService;
    private final MeetingRoomQueueService meetingRoomQueueService;
    private final WaitingRoomQueueServiceImpl waitingRoomQueueService;
    private final FanStatusService fanStatusService;
    private final ObjectMapper objectMapper;

    private final int DEFAULT_CALLTIME = 90;
    private final int DEFAULT_BREAKTIME = 10;
    public final VideoSessionScheduler videoSessionScheduler;


    private static final String VIDEO_SESSION_PREFIX = "video_session";
    private static final String WAITINGROOM_SESSION_PREFIX = "waiting_room_session";


    /**
     * 참가자 세션 참가 webhook 받으면
     * @param payload
     */
    @Override
    public void handleParticipantJoin(OpenViduWebhookDto payload) {
        String sessionId = payload.getSession().getCustomSessionId();
        if(sessionId == null) {
            return;
        }

        //대기실 세션인 경우 넘어간다.
        if(sessionId.startsWith(WAITINGROOM_SESSION_PREFIX)){
            log.info("[Openvidu JOIN] 대기실 세션 입장 완료: SESSION_ID: {}", sessionId);
            return;
        }
        // 아티스트 비디오 세션인 경우 - 비디오 세션 검증
        if (!sessionId.startsWith(VIDEO_SESSION_PREFIX)) return;
        VideoSessionDto session = videoSessionService.getVideoSession(sessionId)
                .orElseThrow(() -> {
                    log.error("[Openvidu JOIN] openvidu participantJoin 시 해당 아티스트 영상통화 세션이 존재하지 않음: SESSION_ID: {}", sessionId);
                    throw new BaseException(BaseResponseStatus.NO_EXIST_SESSION);
                });

        // serverData(Json 문자열) 파싱
        String serverData = payload.getConnection().getServerData();
        if (serverData == null || serverData.isBlank()) {
            log.warn("[Openvidu JOIN] serverData가 비어있음. session={}", sessionId);
            return;
        }
        JsonNode dataNode;
        try {
            dataNode = objectMapper.readTree(serverData); // createConnection에서 JSON 문자열로 보냈으니 그대로 파싱
        } catch (JsonProcessingException e) {
            log.error("[Openvidu JOIN] serverData JSON 파싱 실패: {} | raw={}", e.getMessage(), serverData);
            return;
        }

        // serverData가 JSON 형태라면 파싱
//        dataNode = objectMapper.readTree(serverData);
        String serviceRole = dataNode.path("serviceRole").asText(null);
        String userUuid = dataNode.path("userUuid").asText(null);
        if (serviceRole == null || userUuid == null) {
            log.warn("[Openvidu JOIN] serverData에 필요한 필드 없음. serviceRole={}, userUuid={}, raw={}", serviceRole, userUuid, serverData);
            return;
        }

        // 'FAN'이라면 스케줄러 실행
        if (!serviceRole.equals(UserType.FAN.name())) {
            log.debug("[Openvidu JOIN] FAN 아님 -> 무시. serviceRole={}, session={}", serviceRole, sessionId);
            return;
        }
        String connectionId = payload.getConnection().getConnectionId();
        String fanUuid = dataNode.get("userUuid").asText();

        // 비디으 세션 상태 변경 WAITING -> ACTIVE
        videoSessionService.updateVideoSessionStatusEnteredFan(sessionId, fanUuid, connectionId);
        ChangeFanStatusParticipantVideoSession(sessionId, session, fanUuid);
        log.info("[Openvidu JOIN] 비디오 세션 상태 변경 {} → {}", fanUuid, sessionId);

        // 통화 종료 스케줄링 (예외 방어)
        try {
            videoSessionScheduler.scheduleCallTimeEnd(sessionId, DEFAULT_CALLTIME, DEFAULT_BREAKTIME);
        } catch (Exception ex) {
            log.error("[OpenVidu JOIN] 스케줄러 실행 실패: sessionId={}, err={}", sessionId, ex.getMessage(), ex);
            throw new BaseException(BaseResponseStatus.SCHEDULE_ERROR);
        }
    }

    @Override
    public void handleParticipantLeft(OpenViduWebhookDto payload, Long eventId, String artistUuid) {

    }

    @Override
    public void handleSessionDestroyed(OpenViduWebhookDto payload) {
        String sessionId = payload.getSession().getCustomSessionId();
        if(sessionId == null) {
            return;
        }
        videoSessionService.deleteVideoSession(sessionId);
        meetingRoomQueueService.deleteArtistQueue(sessionId);

        //대기실 세션인 경우 넘어간다.
        if(sessionId.startsWith(WAITINGROOM_SESSION_PREFIX)){
           waitingRoomQueueService.deleteWaitingRoomQueue(sessionId);
        }

    }

    private void ChangeFanStatusParticipantVideoSession(String sessionId, VideoSessionDto session, String fanUuid) {
        // 다음 비디오 세션 상태 가져오기
        String listKey = RedisKeyGenerator.generateVideoSessionIdListKey(session.getEventId());
        int currentVideoIdx = videoSessionIdListService.getIdxByVideoSessionKey(listKey, sessionId);
        if (currentVideoIdx == -1) {
            log.warn("현재 세션이 비디오 세션 리스트에 존재하지 않음 - sessionId={}, listKey={}", sessionId, listKey);
            throw new BaseException(BaseResponseStatus.REDIS_CONNECTION_ERROR);
        }
        String nextVideoSessionKey = videoSessionIdListService.getVideoSessionKeyByIdx(listKey, currentVideoIdx + 1);
        if(nextVideoSessionKey != null) {
            videoSessionService.getVideoSession(nextVideoSessionKey).ifPresent(
                    nextVideoSession -> {
                        fanStatusService.updateFanEnteredSession(fanUuid, session.getArtistUuid(), session.getArtistName(), nextVideoSession.getArtistUuid(), nextVideoSession.getArtistName());
                        log.info("팬 입장 후 팬 상태 수정 완료, fanUuid: {}, currentArtist: {}, nextArtist: {}", fanUuid, session.getArtistName(), nextVideoSession.getArtistName());
                        }
            );
        } else {
            fanStatusService.updateFanEnteredSession(fanUuid, session.getArtistUuid(), session.getArtistName(), null, null);
            log.info("팬 입장 후 팬 상태 수정 완료, fanUuid: {}, currentArtist: {}, nextArtist: {}", fanUuid, session.getArtistName(), "null");
        }
    }
}
