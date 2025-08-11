package com.muse_eum.app.common.scheduler;

import com.muse_eum.app.common.openvidu.OpenViduClient;
import com.muse_eum.app.common.openvidu.dto.ConnectionObjectDto;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.enums.SessionStatus;
import com.muse_eum.app.common.enums.UserType;
import com.muse_eum.app.common.exception.BaseException;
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

    private final SseEmitterService sseEmitterService;

    private final VideoSessionService videoSessionService;
    private final VideoSessionIdListService videoSessionIdListService;
    private final MeetingRoomQueueService meetingRoomQueueService;
    private final WaitingRoomQueueServiceImpl waitingRoomQueueService;
    private final FanStatusService fanStatusService;

    private static final String ROLE_PUBLISHER = "PUBLISHER";
    private static final int BREAK_TIME = 3;


    /* … (생략된 필드 및 의존성 주입) … */

    /** ❸ 세션별 예약 태스크 보관 */
    private final Map<String, ScheduledFuture<?>> futureCache = new ConcurrentHashMap<>();


    /* 세션 강제 종료(또는 이벤트 종료) 시 태스크 취소용 헬퍼 */
    public void cancelScheduledTasks(String sessionId) {
        Optional.ofNullable(futureCache.remove(sessionId))
                .ifPresent(f -> f.cancel(true));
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
        if (f != null) f.cancel(true);
    }

    private void putAndCancelPrevious(String key, ScheduledFuture<?> future) {
        ScheduledFuture<?> old = futureCache.put(key, future);
        if (old != null) old.cancel(true);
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

                // 2) 다음 아티스트 대기열로 이동
                moveFanNextArtistWaitingQueue(eventId, fanUuid, fanStatus);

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
            fanStatusService.getFanStatus(fanUuid).ifPresent(fanStatus -> {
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
                String nextFanUuid = meetingRoomQueueService.popFanFromQueue(eventId, artistUuid);
                if (nextFanUuid == null) {
                    log.info("대기 중인 팬이 없음 - 세션 대기 상태로 변경");
                    videoSessionService.updateVideoSessionStatus(eventId, artistUuid, SessionStatus.WAITING);
                    return;
                }
                // 다음 팬 상태 확인
                Optional<FanStatusDto> nextFanStatus = fanStatusService.getFanStatus(nextFanUuid);
                if (nextFanStatus.isEmpty()) {
                    log.error("해당 팬 상태가 없음 - eventId: {}, nextFanUuid: {}", eventId, nextFanUuid);
                    throw new BaseException(BaseResponseStatus.REDIS_CONNECTION_ERROR);
                }

                // 팬 입장 토큰 생성
                ConnectionObjectDto nextFanConnection = prepareFanConnection(sessionId, nextFanUuid);
//                fanStatusService.updateFanOnlyConnection(nextFanUuid, nextFanConnection.getConnectionId(), nextFanConnection.getToken());

                // TODO: 아티스트에게 다음 팬 정보 sse로 보내야 해요

                // 휴식 시간 후 다음 팬 입장 스케줄링
                scheduleNextFanToken(eventId, artistUuid, nextFanUuid, sessionId, breakTime);

                log.info("다음 팬 처리 완료 - nextFanUuid: {}", nextFanUuid);
            } catch (Exception e) {
                log.error("다음 팬 처리 중 오류 발생", e);
            }  finally {
                if (acquired && lock.isHeldByCurrentThread()) {
                    lock.unlock();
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
                e.getValue().cancel(true);
                return true;
            }
            return false;
        });
    }

}
