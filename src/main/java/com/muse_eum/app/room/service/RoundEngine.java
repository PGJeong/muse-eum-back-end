package com.muse_eum.app.room.service;


import com.muse_eum.app.common.enums.UserType;
import com.muse_eum.app.common.openvidu.OpenViduClient;
import com.muse_eum.app.common.openvidu.dto.ConnectionObjectDto;
import com.muse_eum.app.common.redis.dto.FanStatusDto;
import com.muse_eum.app.common.redis.service.*;
import com.muse_eum.app.common.sse.service.SseEmitterService;
import com.muse_eum.app.stt.service.SttFinalizeService;
import com.muse_eum.app.stt.service.ConversationRecordService;
import com.muse_eum.app.stt.service.ConversationRecordServiceImpl;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.stt.dto.SessionRequestDto;
import org.springframework.data.redis.core.StringRedisTemplate;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoundEngine {
    // redis
    private final ArtistLanesService laneService;
    private final WaitingRoomQueueService waitingRoomQueueService;
    private final VideoSessionIdListService videoSessionIdListService;
    private final FanRecordingListService fanRecordingListService;
    private final FanStatusService fanStatusService;
    private final VideoSessionService videoSessionService;
    private final FanArtistHistoryService fanArtistHistoryService;
    private final SttSessionCollectorService sttSessionCollectorService;

    private final OpenViduClient openViduClient;
    private final SseEmitterService sseEmitterService;
    private final SttFinalizeService sttFinalizeService;
    private final ConversationRecordService conversationRecordService;
    private final RecordingProcessingService recordingProcessingService;
    private final StringRedisTemplate stringRedisTemplate;

    // a. 팬들 한 칸씩 이동
    public List<Transition> rotateLane(long eventId) {
        List<String> sessions = videoSessionIdListService.getVideoSessionIdList(eventId);
        int N = sessions.size();
        if (N==0) return Collections.emptyList();

        List<String> old = laneService.getLanes(eventId);
        if(old.size() < N) laneService.initLanes(eventId, N);
        old = laneService.getLanes(eventId);

        List<Transition> txs = new ArrayList<>();

        // 마지막 레인 완료
        String lastFan = changeNullToEmptyString(old.get(N - 1));
        if(!lastFan.isEmpty()) {
            txs.add(Transition.done(lastFan, N-1, sessions.get(N-1)));
        }

        // 좌 -> 우로 한 칸씩 이동
        String[] next = new String[N];
        Arrays.fill(next, "");
        for(int i = N-2; i >= 0; i--) {
            String fan = changeNullToEmptyString(old.get(i));
            if(!fan.isEmpty()) {
                txs.add(Transition.move(fan, i, i+1, sessions.get(i), sessions.get(i + 1)));
                next[i + 1] = fan;
            }
        }

        // 대기실 -> 레인으로 신규 투입
        String newFan = waitingRoomQueueService.popFanFromWaitingRoomQueue(eventId);
        if(newFan != null && !newFan.isBlank()) {
            txs.add(Transition.enter(newFan, 0, sessions.get(0)));
            next[0] = newFan;
        } else {
            next[0] = changeNullToEmptyString(next[0]);
        }

        // 새로운 레인으로 교체
        laneService.replaceLanes(eventId, Arrays.asList(next));
        return txs;
    }

    public void applyTransitions(Long eventId, List<Transition> transitions) {
        log.info("[RoundEngine] Applying {} transitions for eventId {}", transitions.size(), eventId);
        for (var transition : transitions) {
            log.info("[RoundEngine] Processing transition: {}", transition);
            try {
                switch (transition.type()) {
                    case DONE -> {
                        log.info("[RoundEngine] Start DONE for fan {}", transition.fanUuid());
                        sseEmitterService.sendEventEnd(eventId, transition.fanUuid());
                        // 마지막 세션 연결 끊기 '명령'만 전송
                        Optional<FanStatusDto> fanStatus = fanStatusService.getFanStatus(transition.fanUuid());
                        if (fanStatus.isPresent()) {
                            String previousConnectionId = fanStatus.get().getConnectionId();
                            String previousSessionId = fanStatus.get().getCurrentMeetingSession();
                            if (previousConnectionId != null && !previousConnectionId.isBlank()) {
                                openViduClient.closeConnection(previousSessionId, previousConnectionId);
                            }
                        } else {
                            log.warn("[RoundEngine] fanStatus 없음, 이전 연결 강제 종료 스킵 fan={}", transition.fanUuid());
                        }

                        // 녹화 후처리를 위한 안전장치 추가
                        waitForRecordingsAndProcess(eventId, transition.fanUuid());
                        log.info("[RoundEngine] End DONE for fan {}", transition.fanUuid());
                    }
                    case MOVE -> {
                        log.info("[RoundEngine] Start MOVE for fan {}", transition.fanUuid());
                        // 다음 세션 토큰 발급
                        log.info("[RoundEngine] 다음 세션으로 이동 팬: {}, toSession: {}", transition.fanUuid(), transition.toSessionId());
                        ConnectionObjectDto connection = openViduClient.createConnection(transition.toSessionId(), "PUBLISHER", transition.fanUuid(), UserType.FAN.name());
                        String token = connection.getToken();
                        String connectionId = connection.getConnectionId();
                        log.info("[RoundEngine] 다음 세션 이동 connectionId: {} / 토큰: {}", connectionId, token);

                        // 다음 아티스트 세션 토큰 전달
                        sseEmitterService.sendNextArtistToken(eventId, transition.fanUuid(), token);

                        // 이전 연결 끊기 '명령'만 전송
                        Optional<FanStatusDto> fanStatus = fanStatusService.getFanStatus(transition.fanUuid());
                        if (fanStatus.isPresent()) {
                            String previousConnectionId = fanStatus.get().getConnectionId();
                            String previousSessionId = fanStatus.get().getCurrentMeetingSession();
                            if (previousConnectionId != null && !previousConnectionId.isBlank()) {
                                openViduClient.closeConnection(previousSessionId, previousConnectionId);
                            }
                        } else {
                            log.warn("[RoundEngine] fanStatus 없음, 이전 연결 강제 종료 스킵 fan={}", transition.fanUuid());
                        }

                        // 팬 상태 업데이트 (새로운 연결 정보로)
//                        fanStatusService.updateFanEnteredSession(transition.fanUuid(), transition.toSessionId());
//                        fanStatusService.updateFanOnlyConnection(transition.fanUuid(), connectionId, token);

                        // 팬의 아티스트 대화 기록에 추가
//                        videoSessionService.getVideoSession(transition.toSessionId()).ifPresent(session -> {
//                            fanArtistHistoryService.addArtistToFanHistory(eventId, transition.fanUuid(), session.getArtistUuid());

                            // STT 세션 정보 수집
//                            SessionRequestDto sessionRequest = SessionRequestDto.builder()
//                                    .eventId(eventId)
//                                    .artistUuid(session.getArtistUuid())
//                                    .fanUuid(transition.fanUuid())
//                                    .build();
//                            sttSessionCollectorService.addSttSession(eventId, sessionRequest);
//                        });
                        log.info("[RoundEngine] End MOVE for fan {}", transition.fanUuid());
                    }
                    case ENTER -> {
                        log.info("[RoundEngine] Start ENTER for fan {}", transition.fanUuid());
                        // 대기실에서 레인으로 신규 투입된 팬
                        ConnectionObjectDto connection = openViduClient.createConnection(transition.toSessionId(), "PUBLISHER", transition.fanUuid(), UserType.FAN.name());
                        String token = connection.getToken();
                        String connectionId = connection.getConnectionId();

                        // 다음 아티스트 세션 토큰 전달
                        sseEmitterService.sendNextArtistToken(eventId, transition.fanUuid(), token);

                        // 팬의 아티스트 대화 기록에 추가 및 STT 세션 수집
                        videoSessionService.getVideoSession(transition.toSessionId()).ifPresent(session -> {
                            fanArtistHistoryService.addArtistToFanHistory(eventId, transition.fanUuid(), session.getArtistUuid());

                            // STT 세션 정보 수집
//                            SessionRequestDto sessionRequest = SessionRequestDto.builder()
//                                    .eventId(eventId)
//                                    .artistUuid(session.getArtistUuid())
//                                    .fanUuid(transition.fanUuid())
//                                    .build();
//                            sttSessionCollectorService.addSttSession(eventId, sessionRequest);
                        });
                        log.info("[RoundEngine] End ENTER for fan {}", transition.fanUuid());
                    }
                }
            } catch (Exception e) {
                log.error("applyTransitions 중 예외 발생 type={} fan={} err={}", transition.type(), transition.fanUuid(), e.toString(), e);
            }
        }
    }

    private void waitForRecordingsAndProcess(Long eventId, String fanUuid) {
        // 팬이 만난 아티스트 수를 기반으로 예상 녹화 파일 개수를 계산
        int expectedRecordings = fanArtistHistoryService.getArtistsForFan(eventId, fanUuid).size();
        if (expectedRecordings == 0) {
            log.info("[REC-WAIT] 팬 {}의 녹화 후처리를 건너뜁니다 (만난 아티스트 없음).", fanUuid);
            return;
        }

        String fanRecordingsKey = RedisKeyGenerator.generateVideoRecordingListKey(eventId, fanUuid);
        boolean success = false;
        for (int i = 0; i < 12; i++) { // 최대 60초 대기 (5초 간격)
            Long currentSize = stringRedisTemplate.opsForList().size(fanRecordingsKey);
            currentSize = (currentSize != null) ? currentSize : 0L;
            log.info("[REC-WAIT] 녹화 파일 확인 중... 팬: {}, 예상: {}, 현재: {}", fanUuid, expectedRecordings, currentSize);

            if (currentSize >= expectedRecordings) {
                log.info("[REC-WAIT] 모든 녹화 파일이 준비되었습니다. 후처리를 시작합니다.");
                recordingProcessingService.processFanRecordings(fanUuid, eventId);
                success = true;
                break;
            }
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("[REC-WAIT] 대기 중 인터럽트 발생", e);
                break;
            }
        }

        if (!success) {
            Long finalSize = stringRedisTemplate.opsForList().size(fanRecordingsKey);
            finalSize = (finalSize != null) ? finalSize : 0L;
            log.warn("[REC-WAIT] 시간 초과: 팬 {}의 모든 녹화 파일이 준비되지 않았습니다. 현재 {}/{}개 파일만으로 후처리를 시도합니다.",
                    fanUuid, finalSize, expectedRecordings);
            // 타임아웃 시에도 일단 후처리를 시도하여, 일부라도 처리될 수 있도록 함
            recordingProcessingService.processFanRecordings(fanUuid, eventId);
        }
    }

    private static String changeNullToEmptyString(String s){ return s==null? "": s; }

    public record Transition(Type type, String fanUuid,
                             Integer fromIdx, Integer toIdx,
                             String fromSessionId, String toSessionId) {
        public enum Type { ENTER, MOVE, DONE }
        public static Transition enter(String fan, int to, String toSess){
            return new Transition(Type.ENTER, fan, null, to, null, toSess);
        }
        public static Transition move(String fan, int from, int to, String fromSess, String toSess){
            return new Transition(Type.MOVE, fan, from, to, fromSess, toSess);
        }
        public static Transition done(String fan, int from, String fromSess){
            return new Transition(Type.DONE, fan, from, null, fromSess, null);
        }
    }
}
