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
import com.muse_eum.app.stt.service.ConversationRecordService;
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
    private final ConversationRecordService conversationRecordService;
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
    }

    @Override
    public void handleParticipantLeft(OpenViduWebhookDto payload) {
        if (payload.getSession() == null || payload.getConnection() == null) return;
        String sessionId = payload.getSession().getCustomSessionId();
        VideoSessionDto session = videoSessionService.getVideoSession(sessionId).orElse(null);
        if (session == null) return;
        Long eventId = session.getEventId();
        String artistUuid = session.getArtistUuid();

        String connectionId = payload.getConnection().getConnectionId();
        Object fanObj = stringRedisTemplate.opsForHash().get("event:" + eventId + ":conn2fan", connectionId);
        if (fanObj != null) {
            String fanUuid = fanObj.toString();
            fanStatusService.updateFanOnlyConnection(fanUuid, null, null); // 멱등 정리
            stringRedisTemplate.opsForHash().delete("event:" + eventId + ":conn2fan", connectionId);
            log.info("[OV LEFT] cleaned conn->fan: eventId={} connId={} fan={}", eventId, connectionId, fanUuid);
//            if (!sessionId.startsWith(VIDEO_SESSION_PREFIX)) return;
//
//            Long conversationId = null;
//            try {
//                conversationId = conversationRecordService.createConversationRecord(eventId, artistUuid, fanUuid);
//            } catch (Exception e) {
//                log.error("[CONV] save failed: eventId={}, artist={}, fan={}", eventId, artistUuid, fanUuid, e);
//            }
//            if (conversationId != null) {
//                log.info("[CONV] saved conversationId={} -> enqueue summary", conversationId);
//                conversationRecordService.createConversationRecordSummary(conversationId);
//            } else {
//                log.info("[CONV] no messages — unlock idempotency key for potential retry");
//            }
        }
    }

    @Override
    public void handleSessionDestroyed(OpenViduWebhookDto payload) {
        // 🚨 중요: sessionDestroyed에서는 session 정보가 없을 수 있음
        String sessionId = null;

    }

    private void ChangeFanStatusParticipantVideoSession(String sessionId, VideoSessionDto session, String fanUuid) {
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
