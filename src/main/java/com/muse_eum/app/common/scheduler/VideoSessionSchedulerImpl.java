package com.muse_eum.app.common.scheduler;

import com.muse_eum.app.common.openvidu.OpenViduClient;
import com.muse_eum.app.common.openvidu.dto.ConnectionObjectDto;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.enums.SessionStatus;
import com.muse_eum.app.common.enums.UserType;
import com.muse_eum.app.common.exception.BaseException;
import com.muse_eum.app.common.openvidu.dto.RecordingResponseDto;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.common.redis.dto.FanStatusDto;
import com.muse_eum.app.common.redis.dto.VideoSessionDto;
import com.muse_eum.app.common.redis.service.*;
import com.muse_eum.app.common.sse.service.SseEmitterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class VideoSessionSchedulerImpl implements VideoSessionScheduler {
    private final ScheduledExecutorService localScheduler = Executors.newSingleThreadScheduledExecutor();

    private final RedissonClient redissonClient;
    private final OpenViduClient openViduClient;
//    private final WebClient openViduWebClient;

    private final SseEmitterService sseEmitterService;

    private final VideoSessionService videoSessionService;
    private final VideoSessionIdListService videoSessionIdListService;
    private final MeetingRoomQueueService meetingRoomQueueService;
    private final WaitingRoomQueueServiceImpl waitingRoomQueueService;
    private final FanStatusService fanStatusService;
    private final FinishedFansService finishedFansService;

    private static final String ROLE_PUBLISHER = "PUBLISHER";
    private static final int BREAK_TIME = 3;


    /* … (생략된 필드 및 의존성 주입) … */

    /** ❸ 세션별 예약 태스크 보관 */
    private final Map<String, ScheduledFuture<?>> futureCache = new ConcurrentHashMap<>();


    /* 세션 강제 종료(또는 이벤트 종료) 시 태스크 취소용 헬퍼 */
    public void cancelScheduledTasks(String sessionId) {
        Optional.ofNullable(futureCache.remove(sessionId))
                .ifPresent(f -> f.cancel(false));
    }


    private String getSchedulerName(String sessionId) {
        return "fan-meeting-scheduler-" + sessionId;
    }

    private String callEndKey(String sessionId, String fanUuid) {
        return sessionId + ":fan:" + fanUuid;
    }

    @Override
    public void cancelCallTimer(String sessionId, String fanUuid) {
        String key = callEndKey(sessionId, fanUuid);
        ScheduledFuture<?> f = futureCache.remove(key);
        if (f != null) f.cancel(false);
    }

    private void putAndCancelPrevious(String key, ScheduledFuture<?> future) {
        ScheduledFuture<?> old = futureCache.put(key, future);
        if (old != null) old.cancel(false);
    }

    // 90초 타이머: 세션+팬 단위로 등록 (팬 UUID 캡처!)
    @Override
    public void scheduleCallTimeEnd(String sessionId, String fanUuid, int callTime, int breakTime) {
        ScheduledFuture<?> future = localScheduler.schedule(
                createCallTimeEndTask(sessionId, fanUuid, breakTime),  // ← fanUuid 전달
                callTime, TimeUnit.SECONDS
        );
        putAndCancelPrevious(callEndKey(sessionId, fanUuid), future);
    }

    /**
     * breakTime(10초) 후 다음 팬에게 입장 토큰 발송 스케줄링
     */
    @Override
    public void scheduleNextFanToken(Long eventId, String artistUuid, String fanUuid, String sessionId, int breakTime) {
//        String scheduleName = getSchedulerName(sessionId);
//        RScheduledExecutorService scheduler =
//                redissonClient.getExecutorService(scheduleName);
        log.info("[Scheduling] : 다음 팬 입장 토큰 발송 스캐줄링  Time : {}", breakTime);
        String key = sessionId + ":break";
        ScheduledFuture<?> future = localScheduler.schedule(
                runBreakTimeEnd(eventId, sessionId, fanUuid),
                breakTime, TimeUnit.SECONDS
        );
        putAndCancelPrevious(key, future);
    }

    @Override
    public void startIfIdle(Long eventId, String artistUuid, int breakTime) {
        // 세션 상태 확인
        VideoSessionDto videoSession = videoSessionService.getVideoSession(eventId, artistUuid)
                .orElseThrow(() -> new IllegalStateException("세션이 존재하지 않음"));

        if(videoSession.getStatus() != SessionStatus.WAITING) {
            log.debug("startIfIdle 무시: 세션 상태가 WAITING이 아님 ({}). eventId={}, artist={}",
                    videoSession.getStatus(), eventId, artistUuid);
            return;
        }

       // 아티스트 세션 대기 큐에 팬이 있는지 확인
        Long queueSize = meetingRoomQueueService.getMeetingQueueSize(eventId, artistUuid);
        if (queueSize == null || queueSize == 0) {
            log.debug("startIfIdle 무시: ArtistQueue 비어 있음. eventId={}, artist={}",
                    eventId, artistUuid);
            return;
        }

        // 최초 통화 기동
        log.info("startIfIdle → processNextFan 호출: eventId={}, artist={}, queueSize={}",
                eventId, artistUuid, queueSize);
        processNextFan(eventId, artistUuid, videoSession.getRoomId(), breakTime);
    }


    /**
     * 통화 시간 종료 태스크 생성
     */
    private Runnable createCallTimeEndTask(String sessionId, String fanUuid, int breakTime) {
        return () -> {
            Optional<VideoSessionDto> opt = videoSessionService.getVideoSession(sessionId);
            if (opt.isEmpty()) {
                log.info("해당 비디오 세션이 redis에 없음 - sessionId: {}", sessionId);
                return; // 이미 끝난 세션이면 조용히 종료
            }
            VideoSessionDto vs = opt.get();
            Long eventId = vs.getEventId();
            String artistUuid = vs.getArtistUuid();

            try {
                log.info("통화 시간 종료 처리 시작 - sessionId={}, eventId={}, artistUuid={}, fanUuid={}",
                        sessionId, eventId, artistUuid, fanUuid);

                FanStatusDto fanStatus = fanStatusService.getFanStatus(fanUuid)
                        .orElse(null);
                if (fanStatus == null) {
                    log.warn("팬 상태 없음(이미 이동/종료된 듯) - fanUuid={}, sessionId={}", fanUuid, sessionId);
                    return;
                }

                // 1) 현재 팬 연결 종료
                openViduClient.closeConnection(sessionId, fanStatus.getConnectionId());
//
//                // 2) 녹화 종료
//                openViduClient.stopRecording(vs.getRecordingId())
//                        .doOnSuccess(r -> log.info("stop ok: {}", r.getId()))
//                        .doOnError(e -> log.error("stop fail", e))
//                        .subscribe();

                // 2) "세션 인덱스"로 다음 아티스트 계산 → 마지막이면 종료
                String listKey = RedisKeyGenerator.generateVideoSessionIdListKey(eventId);
                int curIdx = videoSessionIdListService.getIdxByVideoSessionKey(listKey, sessionId);
                if (curIdx < 0) {
                    log.warn("세션 인덱스 조회 실패 – listKey={}, sessionId={}", listKey, sessionId);
                    return;
                }

                String nextSessionId = videoSessionIdListService.getVideoSessionKeyByIdx(listKey, curIdx + 1);
                log.info("여기여기여기!!!!!! nextSessionId  다음 세션 인덱스 Id: {}", nextSessionId);
                if (nextSessionId == null) {
                    // 다음 세션이 없음 = 마지막 아티스트
                    finishedFansService.markFinished(eventId, fanUuid);
                    fanStatusService.deleteFanStatus(fanUuid);
                    log.info("마지막 아티스트 통화 종료 – fanUuid={} 정리 후 종료", fanUuid);
                    // 이 포인트에 세션 종료됐다고 sse 알림 보내기

                    log.info("마지막 아티스트 통화 종료됨을 알리는 sse 전달");
                    sseEmitterService.sendEventEnd(eventId, fanUuid);

                }
//                if(curIdx + 1 >= videoSessionIdListService.getVideoSessionIdList(eventId).size()) {
//                    finishedFansService.markFinished(eventId, fanUuid);
//                    fanStatusService.deleteFanStatus(fanUuid);
//                    log.info("마지막 아티스트 통화 종료 – fanUuid={} 정리 후 종료", fanUuid);
//                }
                else {
//                    String nextSessionId = videoSessionIdListService.getVideoSessionKeyByIdx(listKey, curIdx + 1);
                    // 다음 아티스트 큐로 이동
                    VideoSessionDto next = videoSessionService.getVideoSession(nextSessionId)
                            .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_SESSION));
                    meetingRoomQueueService.addFanToArtistQueue(eventId, next.getArtistUuid(), fanUuid);

                    Long qSize = meetingRoomQueueService.getMeetingQueueSize(eventId, next.getArtistUuid());
                    if (qSize != null && qSize == 1) {
                        // 첫 팬이면 다음 세션 기동
                        startIfIdle(eventId, next.getArtistUuid(), BREAK_TIME);
                    }
                }

                // 3) 세션 상태 업데이트
                videoSessionService.updateVideoSessionStatusOutFan(sessionId);
                log.info("비디오 세션 상태 업데이트 완료 - sessionId={}", sessionId);

                // 4) 다음 팬 처리
                String first = videoSessionIdListService.getFirstVideoSessionKey(eventId);
                if (sessionId.equals(first)) {
                    feedFirstArtistIfNeeded(eventId, artistUuid, BREAK_TIME);
                }
                processNextFan(eventId, artistUuid, sessionId, breakTime);

            } catch (Exception e) {
                log.error("통화 시간 종료 처리 중 오류 - sessionId={}, fanUuid={}", sessionId, fanUuid, e);
            } finally {
                // 🔑 자기 타이머 깔끔히 정리
                cancelCallTimer(sessionId, fanUuid);
            }
        };
    }

    private Runnable runBreakTimeEnd(Long eventId, String sessionId, String fanUuid) {
        // 쉬는 시간 이후에 팬 토큰 전달
        return () -> {
            if (finishedFansService.isFinished(eventId, fanUuid)) {
                log.info("[SKIP] finished 팬 – 토큰 전송 생략: eventId={}, fan={}", eventId, fanUuid);
                return;
            }
            fanStatusService.getFanStatus(fanUuid).ifPresent(fanStatus -> {
                if (fanStatus.getConnectionToken() == null) {
                    log.warn("[SKIP] 토큰 없음 – eventId={}, fan={}", eventId, fanUuid);
                    return;
                }
                log.info("runBreakTimeEnd 쉬는 시간 이후에 팬 토큰 전달  TOKEN: {}", fanStatus.getConnectionToken());
                sseEmitterService.sendNextArtistToken(eventId, fanUuid, fanStatus.getConnectionToken());
            });
        };
    }


    /**
     * 다음 팬을 세션에 연결하는 로직을 처리합니다.
     * 락을 걸고 다음 팬을 pop하여 토큰 생성 및 스케줄링을 진행합니다.
     *
     * @param eventId 이벤트 ID
     * @param artistUuid 아티스트 UUID
     * @param sessionId OpenVidu 세션 ID
     * @param breakTime 다음 팬 입장 전 휴식 시간(초)
     */
    public void processNextFan(Long eventId, String artistUuid, String sessionId, int breakTime) {
        log.info("[Process Next Fan]");
        try {

            String lockKey = "fan-turn-lock:" + eventId + ":" + artistUuid;
            RLock lock = redissonClient.getLock(lockKey);
            boolean acquired = false;

            try {
                // ❶ 최대 5초 대기, 1초 뒤 자동 해제(lease) – 필요에 따라 조절
                acquired = lock.tryLock(5, 10, TimeUnit.SECONDS);
                if (!acquired) {
                    log.warn("락 획득 실패 – 다른 노드가 처리 중, eventId={}, artistUuid={}", eventId, artistUuid);
                    /* ❷ WAITING 상태로 업데이트 */
                    videoSessionService.updateVideoSessionStatus(eventId, artistUuid, SessionStatus.WAITING);
                    return;
                }
                // 대기 큐에서 다음 팬 uuid 조회 및 삭제
                String nextFanUuid = null;

                // finished 팬은 건너뛰고 다음 팬 찾기
                while (meetingRoomQueueService.getMeetingQueueSize(eventId, artistUuid) > 0) {
                    nextFanUuid = meetingRoomQueueService.popFanFromQueue(eventId, artistUuid);

                    if (nextFanUuid == null) {
                        // 경쟁상태로 pop 실패한 케이스: 루프 탈출 후 아래서 WAITING 처리
                        break;
                    }
                    if (finishedFansService.isFinished(eventId, nextFanUuid)) {
                        log.info("[SKIP] finished 팬 – 큐에서 제거 후 다음 팬 탐색: eventId={}, artist={}, fan={}",
                                eventId, artistUuid, nextFanUuid);
                        nextFanUuid = null; // 다음 탐색을 위해 비워두고 continue
                        continue;
                    }
                    // finished가 아니면 사용
                    break;
                }

                if (nextFanUuid == null) {
                    log.info("대기 중인 팬이 없음 - 세션 대기 상태로 변경");
                    videoSessionService.updateVideoSessionStatus(eventId, artistUuid, SessionStatus.WAITING);
                    return;
                }

                if (finishedFansService.isFinished(eventId, nextFanUuid)) {
                    log.info("[SKIP] finished 팬 – 아티스트 큐에서 제거만 하고 스킵: eventId={}, artist={}, fan={}",
                            eventId, artistUuid, nextFanUuid);
                    return; // 또는 다음 팬 계속 pop하려면 재귀/루프 구조로
                }

                // 다음 팬 상태 확인
                Optional<FanStatusDto> nextFanStatus = fanStatusService.getFanStatus(nextFanUuid);
                if (nextFanStatus.isEmpty()) {
                    log.error("해당 팬 상태가 없음 - eventId: {}, nextFanUuid: {}", eventId, nextFanUuid);
                    throw new BaseException(BaseResponseStatus.REDIS_CONNECTION_ERROR);
                }

                try {
                    // 팬 입장 토큰 생성
                    ConnectionObjectDto nextFanConnection = prepareFanConnection(sessionId, nextFanUuid);
    //                fanStatusService.updateFanOnlyConnection(nextFanUuid, nextFanConnection.getConnectionId(), nextFanConnection.getToken());
                    // TODO: 아티스트에게 다음 팬 정보 sse로 보내야 해요
                    // 휴식 시간 후 다음 팬 입장 스케줄링
                    scheduleNextFanToken(eventId, artistUuid, nextFanUuid, sessionId, breakTime);
                } catch (BaseException be) {
                    if (be.getStatus() == BaseResponseStatus.NO_EXIST_SESSION) {
                        log.info("[SKIP] 세션 없음 – 토큰 생성/발송 중단: sessionId={}, fan={}", sessionId, nextFanUuid);
                        // 세션이 사라졌으면 이 아티스트는 사실상 종료 상태. 큐에 잘못 들어갔다면 꺼낸 팬은 다시 ‘다음 아티스트 계산’ 경로로 이동시키거나,
                        // 여기서는 그냥 무시(필요시 보강).
                        return;
                    }
                    throw be;
                }

                log.info("다음 팬 처리 완료 - nextFanUuid: {}", nextFanUuid);
            } catch (Exception e) {
                log.error("다음 팬 처리 중 오류 발생", e);
            }  finally {
                if (acquired && lock.isHeldByCurrentThread()) {
                    lock.unlockAsync().whenComplete((v, ex) -> {
                        if (ex != null) log.warn("unlockAsync failed", ex);
                    });
                }
            }
        } catch (Exception e) {
            log.error("다음 팬 처리 중 오류 발생", e);
        }
    }


    /**
     * OpenVidu 세션에 팬을 위한 연결 토큰을 생성하고 반환합니다.
     *
     * @param sessionId 세션 ID
     * @param fanUuid 팬 UUID
     * @return 팬을 위한 OpenVidu 연결 객체
     */
    public ConnectionObjectDto prepareFanConnection(String sessionId, String fanUuid) {
        // sessionId → eventId 조회
        Long eventId = videoSessionService.getVideoSession(sessionId)
                .map(VideoSessionDto::getEventId)
                .orElse(null);

        if (eventId != null && finishedFansService.isFinished(eventId, fanUuid)) {
            log.info("[SKIP] finished 팬 – 토큰 생성 차단: eventId={}, fan={}", eventId, fanUuid);
            throw new BaseException(BaseResponseStatus.NO_EXIST_SESSION); // 상위에서 조용히 스킵
        }

        try {
//            String upcomingFanUuid = meetingRoomQueueService.getFirstFanInArtistQueue(eventId, artistUuid);
            ConnectionObjectDto connection = openViduClient.createConnection(
                    sessionId,
                    ROLE_PUBLISHER,
                    fanUuid,
                    UserType.FAN.name()
            );
            fanStatusService.updateFanOnlyConnection(fanUuid, connection.getConnectionId(), connection.getToken());
            log.info("팬 토큰 생성 완료 - fanUuid: {}", fanUuid);
            return connection;
        } catch (org.springframework.web.reactive.function.client.WebClientResponseException.NotFound e) {
            log.warn("[SKIP] OV 세션 없음(404) – sessionId={}, fan={}", sessionId, fanUuid);
            throw new BaseException(BaseResponseStatus.NO_EXIST_SESSION);
        } catch (Exception e) {
            log.error("팬 토큰 생성 중 오류 발생 - sessionId: {}, fanUuid: {}, error: {}", sessionId, fanUuid, e.getMessage(), e);
            throw new BaseException(BaseResponseStatus.INTERNAL_SERVER_ERROR);
        }
    }


    public String feedFirstArtistIfNeeded(Long eventId, String firstArtistUuid, int breakSec) {
        String waitingRoomQueueKey = RedisKeyGenerator.generateWaitingRoomQueueKey(eventId);
        String artistKey  = RedisKeyGenerator.generateMeetingRoomQueueKey(eventId, firstArtistUuid);
        String waitingRoomSessionId = RedisKeyGenerator.generateWaitingRoomSessionKey(eventId);


//       WaitingRoom에서 팬 LPOP */
        String firstFanUuid = waitingRoomQueueService.popFanFromWaitingRoomQueue(eventId);
        if (firstFanUuid == null) {
            return null;  // 대기실이 비어 있음
        }

        FanStatusDto fanStatus = fanStatusService.getFanStatus(firstFanUuid)
                .orElseThrow(() -> {
                    log.error("관련 팬 상태 존재하지 않음");
                    throw new BaseException(BaseResponseStatus.NO_EXIST_SESSION);
                });

        // Artist 세션 대기 큐에 삽입
        meetingRoomQueueService.addFanToArtistQueue(eventId, firstArtistUuid, firstFanUuid);

        // connection 종료
        openViduClient.closeConnection(waitingRoomSessionId, fanStatus.getConnectionId());

//        크기 확인 – 첫 팬인지 판단
        Long size = meetingRoomQueueService.getMeetingQueueSize(eventId, firstArtistUuid);
        log.info("[FeedFirstArtistIfNeeded] 현재 아티스트 세션 대기 큐 인원 수: {}", size);
        if (size != null && size == 1) {       // 0 → 1 로 변했을 때만
            log.info("[FeedFirstArtistIfNeeded]  대기실에 첫 팬이 들어온 경우 : startIfIdle 실행");
            startIfIdle(
                    eventId,
                    firstArtistUuid,
                    breakSec);
        }

        log.info("[FeedFirstArtistIfNeeded]  대기실에서 → 아티스트 세션 대기큐로 이동 완료: fanUuid={}, artist={}, queueSize={}",
                firstFanUuid, firstArtistUuid, size);
        return firstFanUuid;
    }

    /**
     * 현재 팬을 다음 아티스트 대기 큐로 이동
     */
    public void moveFanNextArtistWaitingQueue(Long eventId, String fanUuid, FanStatusDto fanStatusDto) {
        String nxtArtistUuid = fanStatusDto.getNextArtistUuid();
        if(nxtArtistUuid == null) {
            // 마지막 아티스트, 행사 종료
            fanStatusService.deleteFanStatus(fanUuid);
            log.info("마지막 아티스트. fanUuid: {}",fanUuid);

//            if(isEventFinished(eventId)) {
//                // 이벤트 종료
//                roomService.
//            }
            return;
        } else {
            // 다음 대기 큐에 팬 추가
            VideoSessionDto nextVideoSession = videoSessionService
                    .getVideoSession(eventId, nxtArtistUuid)
                    .orElseThrow(() -> {
                        log.error("다음 아티스트 세션 상태 없음: eventId {}, fanStatus {}, nextArtist: {}", eventId, fanStatusDto.toString(), fanStatusDto.getNextArtistName());
                        throw new BaseException(BaseResponseStatus.NO_EXIST_SESSION);
                    });
            meetingRoomQueueService.addFanToArtistQueue(eventId, nxtArtistUuid, fanUuid);
            Long queueSize = meetingRoomQueueService.getMeetingQueueSize(eventId, nxtArtistUuid);
            if(queueSize == 1) {
//                첫 팬이라면 (세션 상태는 startIfIdle에서 체크)
                startIfIdle(eventId, nxtArtistUuid, BREAK_TIME);
            }
        }
    }


    public boolean isEventFinished(Long eventId) {
        long waitingSize = waitingRoomQueueService.getWaitingRoomQueueSize(eventId);
        if (waitingSize > 0) return false;

        List<String> videoSessionIdList = videoSessionIdListService.getVideoSessionIdList(eventId);

        for (String sessionId : videoSessionIdList) {
            VideoSessionDto session = videoSessionService.getVideoSession(sessionId)
                    .orElseThrow(() -> new IllegalStateException("세션이 존재하지 않음"));
            Long meetingRoomQueueSize = meetingRoomQueueService.getMeetingQueueSize(eventId, session.getArtistUuid());
            if (meetingRoomQueueSize > 0) return false;
        }

        return true;
    }

    public void cancelAllTasksForSession(String sessionId) {
        // sessionId, sessionId+":break", sessionId+":fan:*" 전부 취소
        futureCache.entrySet().removeIf(e -> {
            if (e.getKey().equals(sessionId)
                    || e.getKey().equals(sessionId + ":break")
                    || e.getKey().startsWith(sessionId + ":fan:")) {
                e.getValue().cancel(false);
                return true;
            }
            return false;
        });
    }
//
//    public void stopVideoRecording(VideoSessionDto session) {
//        String recId = session.getRecordingId();
//        if (recId == null || recId.isBlank()) {
//            log.info("녹화 ID 없음(이미 종료되었거나 녹화 미시작) - sessionId={}", sessionId);
//        } else if (markStopOnce(recId)) {
//            openViduClient.stopRecording(recId)
//                    .timeout(Duration.ofSeconds(30))
//                    // ✅ 이미 멈췄던 케이스는 정상 흐름으로 처리
//                    .onErrorResume(WebClientResponseException.Conflict.class, e -> {
//                        log.info("이미 stop 상태(409) - recId={}", recId);
//                        return Mono.empty();
//                    })
//                    // ✅ 그 외 404/5xx 등은 로깅만 하고 다음 단계 진행 (정책에 따라 알람/재시도 가능)
//                    .doOnError(e -> log.warn("stopRecording 실패 - recId={}, err={}", recId, e.toString()))
//                    .doOnSuccess(r -> log.info("stopRecording 성공 - recId={}, status={}", r.getId(), r.getStatus()))
//                    // (선택) 짧게라도 available 대기
//                    .then(waitAvailableShort(recId)) // ✅ 선택: 2초 x 최대 10회 같은 짧은 폴링
//                    .doFinally(sig -> unmarkStop(recId)) // ✅ 플래그 해제
//                    .subscribe();
//        } else {
//            log.debug("이미 stop 요청 처리중 - recId={}", recId);
//        }
//    }
//
//    private final ConcurrentHashMap<String, Boolean> stopping = new ConcurrentHashMap<>();
//
//    private boolean markStopOnce(String recId) {
//        return stopping.putIfAbsent(recId, Boolean.TRUE) == null;
//    }
//    private void unmarkStop(String recId) {
//        stopping.remove(recId);
//    }
//
//    private Mono<Void> waitAvailableShort(String recId) {
//        final int max = 10;                         // 최대 10회 시도
//        final Duration interval = Duration.ofSeconds(2);
//
//        return Mono.defer(() -> getRecordingReadyOrEmpty(recId)) // 준비 안 됐으면 empty 방출
//                .repeatWhenEmpty(repeat -> repeat
//                        .delayElements(interval)   // 2초 간격으로
//                        .take(max)                 // 최대 10번만 반복
//                )
//                .then()                            // 값은 버리고 완료 신호만
//                .onErrorResume(e -> {
//                    log.warn("available 확인 실패(무시) - recId={}, err={}", recId, e.toString());
//                    return Mono.empty();
//                });
//    }
//
//    /** 상태가 available/stopped 이면 dto 반환, 아직이면 empty, 실패면 error */
//    private Mono<RecordingResponseDto> getRecordingReadyOrEmpty(String recId) {
//        return openViduWebClient.get()
//                .uri("/openvidu/api/recordings/{id}", recId)
//                .retrieve()
//                .bodyToMono(RecordingResponseDto.class)
//                .flatMap(dto -> {
//                    String status = dto.getStatus() == null ? "" : dto.getStatus().toLowerCase();
//                    if ("available".equals(status) || "stopped".equals(status)) {
//                        return Mono.just(dto);
//                    }
//                    if ("failed".equals(status)) {
//                        return Mono.error(new IllegalStateException("Recording failed: " + dto.getId()));
//                    }
//                    return Mono.empty(); // 아직 준비 안 됨 → repeatWhenEmpty 트리거
//                });
//    }

}
