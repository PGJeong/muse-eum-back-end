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
import org.redisson.api.RScheduledExecutorService;
import org.redisson.api.RScheduledFuture;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import java.io.Serializable;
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
    private static final int BREAK_TIME = 10;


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

    /**
     * callTime 후 실행될 자동 퇴장 스케줄링
     */
    @Override
    public void scheduleCallTimeEnd(String sessionId, int callTime, int breakTime) {
//        String scheduleName = getSchedulerName(sessionId);
//        RScheduledExecutorService scheduler = redissonClient.getExecutorService(scheduleName);

        /** ❸ 예약 future 저장 */
        ScheduledFuture<?> future =
                localScheduler.schedule(createCallTimeEndTask(sessionId, breakTime),
                        callTime, TimeUnit.SECONDS);
        futureCache.put(sessionId, future);
    }

    /**
     * breakTime(10초) 후 다음 팬에게 입장 토큰 발송 스케줄링
     */
    @Override
    public void scheduleNextFanToken(Long eventId, String artistUuid, String fanUuid, String sessionId, int breakTime) {
//        String scheduleName = getSchedulerName(sessionId);
//        RScheduledExecutorService scheduler =
//                redissonClient.getExecutorService(scheduleName);

        ScheduledFuture<?> future =
                localScheduler.schedule(runBreakTimeEnd(eventId, sessionId, fanUuid),
                        breakTime, TimeUnit.SECONDS);

        futureCache.put(sessionId + ":break", future);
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
    private Runnable createCallTimeEndTask(String sessionId, int breakTime) {
        return () -> {
            Optional<VideoSessionDto> videoSessionStatus = videoSessionService.getVideoSession(sessionId);
            if(videoSessionStatus.isEmpty()) {
                log.info("해당 비디오 세션이 redis에 없음  - sessionId: {}", sessionId);
                throw new BaseException(BaseResponseStatus.NO_EXIST_SESSION);
            }
            Long eventId = videoSessionStatus.get().getEventId();
            String artistUuid = videoSessionStatus.get().getArtistUuid();
            String fanUuid = videoSessionStatus.get().getCurrentFanUuid();

            try {
                log.info("통화 시간 종료 처리 시작 - sessionId: {}, eventId: {}, artistUuid: {}, fanUuid: {}",
                        sessionId, eventId, artistUuid, fanUuid);

                // 1. 현재 팬 커넥션 종료 후 다음 아티스트 대기실 큐로 이동
                FanStatusDto fanStatus = fanStatusService.getFanStatus(fanUuid)
                                .orElseThrow(() -> {
                                    log.error("redis에서 팬 상태를 찾을 수 없음. schedulers createCallTimeEndTask fanUUid: {}", fanUuid);
                                    throw new BaseException(BaseResponseStatus.REDIS_CONNECTION_ERROR);
                                });
                // 커넥션 종료
                String connectionId = fanStatus.getConnectionId();
                openViduClient.closeConnection(sessionId, connectionId);

                // 다음 대기 큐로 이동
                moveFanNextArtistWaitingQueue(eventId, fanUuid, fanStatus);

                String firstArtistSessionKey =
                        videoSessionIdListService.getFirstVideoSessionKey(eventId);

                // 첫 번째 아티스트라면 대기실에서 팬을 현재 아티스트 세션 대기열로 가져오는 트리거
                if(sessionId.equals(firstArtistSessionKey)) {
                    feedFirstArtistIfNeeded(eventId, artistUuid, BREAK_TIME);
                }

                // 2. 비디오 세션 상태 변경 (현재 팬 퇴장)
                videoSessionService.updateVideoSessionStatusOutFan(sessionId);
                log.info("비디오 세션 상태 업데이트 완료 - sessionId: {}", sessionId);


                // 3. 다음 팬 처리
                processNextFan(eventId, artistUuid, sessionId, breakTime);

            } catch (Exception e) {
                log.error("통화 시간 종료 처리 중 오류 발생 - sessionId: {}, eventId: {}, artistUuid: {}, fanUuid: {}",
                        sessionId, eventId, artistUuid, fanUuid, e);
            }
        };
    }

    private Runnable runBreakTimeEnd(Long eventId, String sessionId, String fanUuid) {
        // 쉬는 시간 이후에 팬 토큰 전달
        return () -> {
            fanStatusService.getFanStatus(fanUuid).ifPresent(fanStatus -> {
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
        try {

            String lockKey = "fan-turn-lock:" + eventId + ":" + artistUuid;
            RLock lock = redissonClient.getLock(lockKey);
            boolean acquired = false;

            try {
                // ❶ 최대 5초 대기, 1초 뒤 자동 해제(lease) – 필요에 따라 조절
                acquired = lock.tryLock(5, 1, TimeUnit.SECONDS);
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
                fanStatusService.updateFanOnlyConnection(nextFanUuid, nextFanConnection.getConnectionId(), nextFanConnection.getToken());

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

//       WaitingRoom에서 팬 LPOP */
        String firstFanUuid = waitingRoomQueueService.popFanFromWaitingRoomQueue(eventId);
        if (firstFanUuid == null) {
            return null;  // 대기실이 비어 있음
        }
        // Artist 세션 대기 큐에 삽입
        meetingRoomQueueService.addFanToArtistQueue(eventId, firstArtistUuid, firstFanUuid);

//        크기 확인 – 첫 팬인지 판단
        Long size = meetingRoomQueueService.getMeetingQueueSize(eventId, firstArtistUuid);
        log.info("현재 아티스트 세션 대기 큐 인원 수: {}", size);
        if (size != null && size == 1) {       // 0 → 1 로 변했을 때만
            log.info("대기실에 첫 팬이 들어온 경우 : startIfIdle 실행");
            startIfIdle(
                    eventId,
                    firstArtistUuid,
                    breakSec);
        }

        log.info("대기실에서 → 아티스트 세션 대기큐로 이동 완료: fanUuid={}, artist={}, queueSize={}",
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
//
//
//    public static class PublishNextFanTask implements Runnable, Serializable {
//        @org.redisson.api.annotation.RInject
//        private transient RedissonClient redisson;
//        private final NextFanTokenMessage msg;
//        public PublishNextFanTask(NextFanTokenMessage msg){ this.msg = msg; }
//        @Override public void run() {
//            redisson.getTopic("next-fan-token-topic").publish(msg);
//        }
//    }
}
