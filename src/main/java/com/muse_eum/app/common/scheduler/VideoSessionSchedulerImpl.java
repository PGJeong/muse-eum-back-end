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
import com.muse_eum.app.room.service.FanWaitingQueueService;
import com.muse_eum.app.room.service.RoomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RScheduledExecutorService;
import org.redisson.api.RScheduledFuture;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class VideoSessionSchedulerImpl implements VideoSessionScheduler {
    private final RedissonClient redissonClient;
    private final OpenViduClient openViduClient;

    private final SseEmitterService sseEmitterService;

    private final VideoSessionService videoSessionService;
    private final VideoSessionIdListService videoSessionIdListService;
    private final MeetingRoomQueueService meetingRoomQueueService;
    private final FanWaitingQueueService fanWaitingQueueService;
    private final FanStatusService fanStatusService;
    private final RoomService roomService;

    private static final String ROLE_PUBLISHER = "PUBLISHER";
    private static final int BREAK_TIME = 10;


    /* … (생략된 필드 및 의존성 주입) … */

    /** ❸ 세션별 예약 태스크 보관 */
    private final Map<String, RScheduledFuture<?>> futureCache = new ConcurrentHashMap<>();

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
        String scheduleName = getSchedulerName(sessionId);
        RScheduledExecutorService scheduler = redissonClient.getExecutorService(scheduleName);

        /** ❸ 예약 future 저장 */
        RScheduledFuture<?> future =
                scheduler.schedule(createCallTimeEndTask(sessionId, breakTime),
                        callTime, TimeUnit.SECONDS);
        futureCache.put(sessionId, future);
    }

    /**
     * breakTime(10초) 후 다음 팬에게 입장 토큰 발송 스케줄링
     */
    @Override
    public void scheduleNextFanToken(Long eventId, String artistUuid, String fanUuid, String sessionId, int breakTime) {
        String scheduleName = getSchedulerName(sessionId);
        RScheduledExecutorService scheduler =
                redissonClient.getExecutorService(scheduleName);

        RScheduledFuture<?> future =
                scheduler.schedule(runBreakTimeEnd(eventId, sessionId, fanUuid),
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
        fanWaitingQueueService.processNextFan(eventId, artistUuid, videoSession.getRoomId(), breakTime);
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
                fanWaitingQueueService.moveFanNextArtistWaitingQueue(eventId, fanUuid, fanStatus);

                String firstArtistSessionKey =
                        videoSessionIdListService.getFirstVideoSessionKey(eventId);

                // 첫 번째 아티스트라면 대기실에서 팬을 현재 아티스트 세션 대기열로 가져오는 트리거
                if(sessionId.equals(firstArtistSessionKey)) {
                    fanWaitingQueueService.feedFirstArtistIfNeeded(eventId, artistUuid, BREAK_TIME);
                }

                // 2. 비디오 세션 상태 변경 (현재 팬 퇴장)
                videoSessionService.updateVideoSessionStatusOutFan(sessionId);
                log.info("비디오 세션 상태 업데이트 완료 - sessionId: {}", sessionId);


                // 3. 다음 팬 처리
                fanWaitingQueueService.processNextFan(eventId, artistUuid, sessionId, breakTime);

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
}
