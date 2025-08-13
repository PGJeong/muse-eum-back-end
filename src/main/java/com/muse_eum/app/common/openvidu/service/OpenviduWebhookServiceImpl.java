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
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class OpenviduWebhookServiceImpl implements OpenViduWebhookService{
    private final OpenViduClient openViduClient;
    private final VideoSessionService videoSessionService;
    private final VideoSessionIdListService videoSessionIdListService;
    private final MeetingRoomQueueService meetingRoomQueueService;
    private final WaitingRoomQueueServiceImpl waitingRoomQueueService;
    private final FanStatusService fanStatusService;
    private final FinishedFansService finishedFansService;
    private final ObjectMapper objectMapper;

    private final org.springframework.data.redis.core.StringRedisTemplate stringRedisTemplate; //

    private final int DEFAULT_CALLTIME = 60;
    private final int DEFAULT_BREAKTIME = 3;
    public final VideoSessionScheduler videoSessionScheduler;


    private static final String VIDEO_SESSION_PREFIX = "video_session";
    private static final String WAITINGROOM_SESSION_PREFIX = "waiting_room_session";


    /**
     * 참가자 세션 참가 webhook 받으면
     * @param payload
     */
    @Override
    public void handleParticipantJoin(OpenViduWebhookDto payload) {
        if (payload.getSession() == null || payload.getSession().getCustomSessionId() == null) {
            log.warn("[OV JOIN] session null: {}", payload);
            return;
        }
        if (payload.getConnection() == null) {
            log.warn("[OV JOIN] connection null: session={}", payload.getSession().getCustomSessionId());
            return;
        }

        String sessionId   = payload.getSession().getCustomSessionId();
        String connectionId= payload.getConnection().getConnectionId();
        String serverData  = payload.getConnection().getServerData(); // createConnection 시 넣은 JSON

        // (1) 비디오 세션만 처리하고 싶다면 prefix 체크 유지
        // if (!sessionId.startsWith(VIDEO_SESSION_PREFIX)) return;

        // (2) session → eventId 조회 (DB/캐시). createConnection 때 serverData에 eventId를 넣었다면 그걸 쓰면 됨.
        VideoSessionDto session = videoSessionService.getVideoSession(sessionId).orElse(null);
        if (session == null) {
            log.warn("[OV JOIN] unknown session: {}", sessionId);
            return;
        }
        Long eventId = session.getEventId();

        // (3) serverData에서 FAN / fanUuid 추출
        String fanUuid;
        String serviceRole;
        try {
            JsonNode node = objectMapper.readTree(serverData);
            serviceRole = node.path("serviceRole").asText(null);
            fanUuid     = node.path("userUuid").asText(null);
        } catch (Exception e) {
            log.warn("[OV JOIN] serverData parse fail: raw={}", serverData);
            return;
        }
        if (!UserType.FAN.name().equals(serviceRole) || fanUuid == null) {
            log.debug("[OV JOIN] not FAN or no userUuid: role={}, session={}", serviceRole, sessionId);
            return;
        }

        // (4) 역인덱스 저장: connId -> fanUuid  (left 처리/디버깅용)
        stringRedisTemplate.opsForHash().put("event:" + eventId + ":conn2fan", connectionId, fanUuid);

        // (선택) 멱등: 현재 연결 아이디만 덮어쓰기 (토큰은 B단계에서 이미 저장했으니 건드리지 않음)
        // fanStatusService.setCurrentConnectionId(eventId, fanUuid, connectionId);

        log.info("[OV JOIN] mapped conn->fan: eventId={} connId={} fan={}", eventId, connectionId, fanUuid);

        // 🔒 Null Safety 강화
//        if(payload.getSession() == null || payload.getSession().getCustomSessionId() == null) {
//            log.warn("[Openvidu JOIN] Session 정보가 없음: {}", payload);
//            return;
//        }
//
//        String sessionId = payload.getSession().getCustomSessionId();
//        log.info("[Openvidu JOIN] 참가자 입장 처리 시작: sessionId={}", sessionId);

//        //대기실 세션인 경우 넘어간다.
//        if(sessionId.startsWith(WAITINGROOM_SESSION_PREFIX)){
//            log.info("[Openvidu JOIN] 대기실 세션 입장 완료: SESSION_ID: {}", sessionId);
//            return;
//        }
//        // 아티스트 비디오 세션인 경우 - 비디오 세션 검증
//        if (!sessionId.startsWith(VIDEO_SESSION_PREFIX)) return;
//        VideoSessionDto session = videoSessionService.getVideoSession(sessionId)
//                .orElseThrow(() -> {
//                    log.error("[Openvidu JOIN] openvidu participantJoin 시 해당 아티스트 영상통화 세션이 존재하지 않음: SESSION_ID: {}", sessionId);
//                    throw new BaseException(BaseResponseStatus.NO_EXIST_SESSION);
//                });
//
//        // 🔒 Connection Null Check 추가
//        if(payload.getConnection() == null) {
//            log.warn("[Openvidu JOIN] Connection 정보가 없음: sessionId={}", sessionId);
//            return;
//        }
//
//        // serverData(Json 문자열) 파싱
//        String serverData = payload.getConnection().getServerData();
//        if (serverData == null || serverData.isBlank()) {
//            log.warn("[Openvidu JOIN] serverData가 비어있음. session={}", sessionId);
//            return;
//        }
//        JsonNode dataNode;
//        try {
//            dataNode = objectMapper.readTree(serverData); // createConnection에서 JSON 문자열로 보냈으니 그대로 파싱
//        } catch (JsonProcessingException e) {
//            log.error("[Openvidu JOIN] serverData JSON 파싱 실패: {} | raw={}", e.getMessage(), serverData);
//            return;
//        }

//        // serverData가 JSON 형태라면 파싱
////        dataNode = objectMapper.readTree(serverData);
//        String serviceRole = dataNode.path("serviceRole").asText(null);
//        String userUuid = dataNode.path("userUuid").asText(null);
//        if (serviceRole == null || userUuid == null) {
//            log.warn("[Openvidu JOIN] serverData에 필요한 필드 없음. serviceRole={}, userUuid={}, raw={}", serviceRole, userUuid, serverData);
//            return;
//        }
//
//        // 'FAN'이라면 스케줄러 실행
//        if (!serviceRole.equals(UserType.FAN.name())) {
//            log.debug("[Openvidu JOIN] FAN 아님 -> 무시. serviceRole={}, session={}", serviceRole, sessionId);
//            return;
//        }
//        String connectionId = payload.getConnection().getConnectionId();
//        String fanUuid = dataNode.get("userUuid").asText();
//        // finish 팬 지연 입장 차단
//        Long eventId = session.getEventId();
//        if (finishedFansService.isFinished(eventId, fanUuid)) {
//            log.warn("[Openvidu JOIN] finished 팬의 지연 입장 감지 – 즉시 종료: eventId={}, fan={}, session={}",
//                    eventId, fanUuid, sessionId);
//            try {
//                openViduClient.closeConnection(sessionId, connectionId);
//            } catch (Exception ignore) {}
//            return;
//        }
//        // 비디으 세션 상태 변경 WAITING -> ACTIVE
//        videoSessionService.updateVideoSessionStatusEnteredFan(sessionId, fanUuid, connectionId);
//        ChangeFanStatusParticipantVideoSession(sessionId, session, fanUuid);
//        log.info("[Openvidu JOIN] 비디오 세션 상태 변경 {} → {}", fanUuid, sessionId);
//
//
////        if(session.getRecordingId() == null) {
////            // 녹화 시작
////            startVideoRecording(sessionId);
////        }
//
//        // 통화 종료 스케줄링 (예외 방어)
//        try {
//            videoSessionScheduler.scheduleCallTimeEnd(sessionId, fanUuid, DEFAULT_CALLTIME, DEFAULT_BREAKTIME);
//        } catch (Exception ex) {
//            log.error("[OpenVidu JOIN] 스케줄러 실행 실패: sessionId={}, err={}", sessionId, ex.getMessage(), ex);
//            throw new BaseException(BaseResponseStatus.SCHEDULE_ERROR);
//        }
    }

    @Override
    public void handleParticipantLeft(OpenViduWebhookDto payload) {
        if (payload.getSession() == null || payload.getConnection() == null) return;
        String sessionId = payload.getSession().getCustomSessionId();
        VideoSessionDto session = videoSessionService.getVideoSession(sessionId).orElse(null);
        if (session == null) return;
        Long eventId = session.getEventId();

        String connectionId = payload.getConnection().getConnectionId();
        Object fanObj = stringRedisTemplate.opsForHash().get("event:" + eventId + ":conn2fan", connectionId);
        if (fanObj != null) {
            String fanUuid = fanObj.toString();
            fanStatusService.updateFanOnlyConnection(fanUuid, null, null); // 멱등 정리
            stringRedisTemplate.opsForHash().delete("event:" + eventId + ":conn2fan", connectionId);
            log.info("[OV LEFT] cleaned conn->fan: eventId={} connId={} fan={}", eventId, connectionId, fanUuid);
        }
// 🔒 Null Safety 추가
//        if(payload.getSession() == null || payload.getSession().getCustomSessionId() == null) {
//            log.warn("[Participant Left] Session 정보가 없음: {}", payload);
//            return;
//        }
//
//        if(payload.getConnection() == null) {
//            log.warn("[Participant Left] Connection 정보가 없음: {}", payload);
//            return;
//        }

//        String sessionId = payload.getSession().getCustomSessionId();
//        String connectionId = payload.getConnection().getConnectionId();
//
//        // FAN이면 그 팬의 90초 타이머만 취소 (스케줄러 API 사용)
//        if (isFan(payload)) {
//            String fanUuid = extractFanUuid(payload);
//            if (fanUuid != null) {
//                videoSessionScheduler.cancelCallTimer(sessionId, fanUuid);
//            }
//        }
//
//
//        log.info("[Participant Left] 참가자 퇴장: sessionId={}, connectionId={}", sessionId, connectionId);

    }

    @Override
    public void handleSessionDestroyed(OpenViduWebhookDto payload) {
        // 🚨 중요: sessionDestroyed에서는 session 정보가 없을 수 있음
        String sessionId = null;

//        // sessionId 추출 시도 (여러 방법으로)
//        if (payload.getSession() != null && payload.getSession().getCustomSessionId() != null) {
//            sessionId = payload.getSession().getCustomSessionId();
//        } else if (payload.getSessionId() != null) {
//            // OpenViduWebhookDto에 직접 sessionId 필드가 있다면
//            sessionId = payload.getSessionId();
//        } else {
//            log.error("[Session Destroyed] sessionId를 찾을 수 없음: {}", payload);
//            return;
//        }
//
//        // 타이머 정리
//        videoSessionScheduler.cancelAllTasksForSession(sessionId);
////
//        log.info("[Session Destroyed] 세션 종료 처리: sessionId={}", sessionId);
//
//        try {
//            //대기실 세션인 경우
//            if(sessionId.startsWith(WAITINGROOM_SESSION_PREFIX)){
//                waitingRoomQueueService.deleteWaitingRoomQueue(sessionId);
//                log.info("[Session Destroyed] 대기실 세션 정리 완료: {}", sessionId);
//            } else {
//                videoSessionService.deleteVideoSession(sessionId);
//                meetingRoomQueueService.deleteArtistQueue(sessionId);
//            }
//
//            log.info("[Session Destroyed] 세션 정리 완료: sessionId={}", sessionId);
//
//        } catch (Exception e) {
//            log.error("[Session Destroyed] 세션 정리 실패: sessionId={}, error={}", sessionId, e.getMessage(), e);
//        }

    }

    private void ChangeFanStatusParticipantVideoSession(String sessionId, VideoSessionDto session, String fanUuid) {
//        // 다음 비디오 세션 상태 가져오기
//        String listKey = RedisKeyGenerator.generateVideoSessionIdListKey(session.getEventId());
//        int currentVideoIdx = videoSessionIdListService.getIdxByVideoSessionKey(listKey, sessionId);
//        if (currentVideoIdx == -1) {
//            log.warn("현재 세션이 비디오 세션 리스트에 존재하지 않음 - sessionId={}, listKey={}", sessionId, listKey);
//            throw new BaseException(BaseResponseStatus.REDIS_CONNECTION_ERROR);
//        }
//        String nextVideoSessionKey = videoSessionIdListService.getVideoSessionKeyByIdx(listKey, currentVideoIdx + 1);
//        if(nextVideoSessionKey != null) {
//            videoSessionService.getVideoSession(nextVideoSessionKey).ifPresent(
//                    nextVideoSession -> {
//                        fanStatusService.updateFanEnteredSession(fanUuid, session.getArtistUuid(), session.getArtistName(), nextVideoSession.getArtistUuid(), nextVideoSession.getArtistName());
//                        log.info("팬 입장 후 팬 상태 수정 완료, fanUuid: {}, currentArtist: {}, nextArtist: {}", fanUuid, session.getArtistName(), nextVideoSession.getArtistName());
//                        }
//            );
//        } else {
//            fanStatusService.updateFanEnteredSession(fanUuid, session.getArtistUuid(), session.getArtistName(), null, null);
//            log.info("팬 입장 후 팬 상태 수정 완료, fanUuid: {}, currentArtist: {}, nextArtist: {}", fanUuid, session.getArtistName(), "null");
//        }
        final Long eventId = session.getEventId();
        final String listKey = RedisKeyGenerator.generateVideoSessionIdListKey(eventId);

        // 1) 인덱스 조회 (실패 시 폴백)
        int currentIdx = videoSessionIdListService.getIdxByVideoSessionKey(listKey, sessionId);
        if (currentIdx == -1) {
            // 폴백: 리스트 전체에서 sessionId 직접 탐색(서비스 구현체에 맞게 보정)
            try {
                // 필요시 videoSessionIdListService.getVideoSessionIdList(eventId) 사용
                String firstKey = videoSessionIdListService.getFirstVideoSessionKey(eventId); // 예시
                // 여기서 전체 리스트를 가져와 직접 index 계산하는 유틸을 쓰는 게 가장 안전
                currentIdx = videoSessionIdListService.getIdxByVideoSessionKey(listKey, sessionId);
            } catch (Exception ignore) { /* no-op */ }
        }

        String nextKey = null;
        if (currentIdx >= 0) {
            nextKey = videoSessionIdListService.getVideoSessionKeyByIdx(listKey, currentIdx + 1);
        } else {
            log.warn("[FanState] 세션 인덱스 조회 실패 – sessionId={}, listKey={}", sessionId, listKey);
        }

        // 2) nextKey가 있어도 DTO가 없을 수 있으니 반드시 폴백 처리
        String nextArtistUuid = null;
        String nextArtistName = null;
        if (nextKey != null) {
            Optional<VideoSessionDto> nextOpt = videoSessionService.getVideoSession(nextKey);
            if (nextOpt.isPresent()) {
                nextArtistUuid = nextOpt.get().getArtistUuid();
                nextArtistName = nextOpt.get().getArtistName();
            } else {
                log.warn("[FanState] next 세션 DTO 없음 – nextKey={}, sessionId={}", nextKey, sessionId);
                // 폴백: next=null 처리 (이게 가장 안전)
            }
        }

        // 3) 상태 '항상' 갱신 (최소 current는 반영, next는 null일 수 있음)
        fanStatusService.updateFanEnteredSession(
                fanUuid,
                session.getArtistUuid(), session.getArtistName(),
                nextArtistUuid, nextArtistName
        );

        log.info("팬 입장 후 팬 상태 수정 완료, fanUuid: {}, currentArtist: {}, nextArtist: {}",
                fanUuid, session.getArtistName(), (nextArtistName != null ? nextArtistName : "null"));
    }


    private boolean isFan(OpenViduWebhookDto payload) {
        try {
            String sd = Optional.ofNullable(payload.getConnection())
                    .map(c -> c.getServerData()).orElse(null);
            if (sd == null || sd.isBlank()) return false;
            JsonNode node = objectMapper.readTree(sd);
            return UserType.FAN.name().equals(node.path("serviceRole").asText(null));
        } catch (Exception e) {
            log.warn("[Webhook] serverData 판독 실패: {}", e.getMessage());
            return false;
        }
    }

    private String extractFanUuid(OpenViduWebhookDto payload) {
        try {
            String sd = Optional.ofNullable(payload.getConnection())
                    .map(c -> c.getServerData()).orElse(null);
            if (sd == null || sd.isBlank()) return null;
            JsonNode node = objectMapper.readTree(sd);
            return node.path("userUuid").asText(null);
        } catch (Exception e) {
            log.warn("[Webhook] fanUuid 추출 실패: {}", e.getMessage());
            return null;
        }
    }

    private void startVideoRecording(String sessionId) {
        // 통화 녹화 시작 - recording start!
        try {
            String current = videoSessionService.getVideoSession(sessionId)
                    .map(VideoSessionDto::getRecordingId).orElse(null);
            if (current != null) {
                log.info("[RECORDING] 이미 녹화중: sessionId={}, recordingId={}", sessionId, current);
                return;
            }

            String recordingName = RedisKeyGenerator.generateVideoSessionRecordingKey(sessionId);
            openViduClient.startRecording(sessionId, recordingName)
                    .doOnSuccess(recording -> {
                        log.info("[RECORDING] 녹화 시작 성공: sessionId={}, recordingId={}", sessionId, recording.getId());
                        // Redis에 recordingId 저장 (종료시 사용)
                        videoSessionService.updateVideoSessionRecordingId(sessionId, recording.getId());
        })
                    .onErrorResume(WebClientResponseException.Conflict.class, ex -> {
            log.warn("[RECORDING] 이미 녹화중으로 보임: sessionId={}, msg={}", sessionId, ex.getResponseBodyAsString());
            return Mono.empty(); // 혹은 /recordings 조회 후 동기화
        })
                .doOnError(error -> log.error("[RECORDING] 녹화 시작 실패: sessionId={}, error={}", sessionId, error.getMessage()))
                .block(); // 비동기로 실행
        } catch (Exception ex) {
            log.error("[RECORDING] 녹화 시작 예외: sessionId={}, error={}", sessionId, ex.getMessage());
        }
    }
}
