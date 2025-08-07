package com.muse_eum.app.common.scheduler;

import com.muse_eum.app.common.WebClient.openvidu.OpenViduClient;
import com.muse_eum.app.common.WebClient.openvidu.dto.ConnectionObjectDto;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.enums.SessionStatus;
import com.muse_eum.app.common.enums.UserType;
import com.muse_eum.app.common.exception.BaseException;
import com.muse_eum.app.common.redis.dto.FanStatusDto;
import com.muse_eum.app.common.redis.dto.VideoSessionDto;
import com.muse_eum.app.common.redis.service.FanStatusService;
import com.muse_eum.app.common.redis.service.MeetingRoomQueueService;
import com.muse_eum.app.common.redis.service.VideoSessionService;
import com.muse_eum.app.common.sse.service.SseEmitterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RScheduledExecutorService;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class VideoSessionSchedulerImpl implements VideoSessionScheduler {
//    private static final String SCHEDULER_NAME = "fan-meeting-scheduler";
    private final RedissonClient redissonClient;
    private final OpenViduClient openViduClient;
    private final SseEmitterService sseEmitterService;
    private final VideoSessionService videoSessionService;
    private final MeetingRoomQueueService meetingRoomQueueService;
    private final FanStatusService fanStatusService;
    private static final String ROLE_PUBLISHER = "PUBLISHER";

    private String getSchedulerName(String artistUuid) {
        return "fan-meeting-scheduler-" + artistUuid;
    }

    /**
     * callTime 후 실행될 자동 퇴장 스케줄링
     */
    @Override
    public void scheduleCallTimeEnd(String sessionId, int callTime, int breakTime) {
        String scheduleName = getSchedulerName(sessionId);
        RScheduledExecutorService scheduler = redissonClient.getExecutorService(scheduleName);

        // callTime 끝난 후  자동 퇴장 시키기
         scheduler.schedule(createCallTimeEndTask(sessionId, breakTime), callTime, TimeUnit.SECONDS);
    }

    /**
     * breakTime(10초) 후 다음 팬에게 입장 토큰 발송 스케줄링
     */
    @Override
    public void scheduleNextFanToken(Long eventId, String artistUuid, String fanUuid, String sessionId, int breakTime) {
        String scheduleName = getSchedulerName(artistUuid);
        RScheduledExecutorService scheduler = redissonClient.getExecutorService(scheduleName);

        scheduler.schedule(runBreakTimeEnd(sessionId), breakTime, TimeUnit.SECONDS); 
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
                fanStatusService.getFanStatus(fanUuid).ifPresentOrElse(fanStatus -> {
                    // 커넥션 종료
                    String connectionId = fanStatus.getConnectionId();
                    openViduClient.closeConnection(sessionId, connectionId);

                    // 다음 대기 큐로 이동
                    moveFanNextArtistWaitingQueue(eventId, fanUuid, fanStatus);
                }, () -> {
                    log.error("redis에서 팬 상태를 찾을 수 없음. schedulers createCallTimeEndTask fanUUid: {}", fanUuid);
                    throw new BaseException(BaseResponseStatus.REDIS_CONNECTION_ERROR);
                });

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

    /**
     * 다음 팬 처리 로직
     */
    private void processNextFan(Long eventId, String artistUuid, String sessionId, int breakTime) {
        try {
            // 대기 큐에서 다음 팬 가져오기
            String nextFanUuid = meetingRoomQueueService.getFirstFanInArtistQueue(eventId, artistUuid);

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

            // 큐에서 다음 팬 제거
            Long deletedCount = meetingRoomQueueService.removeFanFromArtistQueue(eventId, artistUuid, nextFanUuid);
            if (deletedCount <= 0) {
                log.error("큐에서 팬 삭제 실패 - eventId: {}, nextFanUuid: {}", eventId, nextFanUuid);
                throw new BaseException(BaseResponseStatus.REDIS_CONNECTION_ERROR);
            }

            // 팬 입장 토큰 생성
            ConnectionObjectDto nextFanConnection = prepareNextFanConnection(eventId, artistUuid, sessionId);

            // 팬에게 토큰 전달
            sseEmitterService.sendNextArtistToken(eventId, nextFanUuid, nextFanConnection);

            // 휴식 시간 후 다음 팬 입장 스케줄링
            scheduleNextFanToken(eventId, artistUuid, nextFanUuid, sessionId, breakTime);

            log.info("다음 팬 처리 완료 - nextFanUuid: {}", nextFanUuid);

        } catch (Exception e) {
            log.error("다음 팬 처리 중 오류 발생", e);
        }
    }

    /**
     * 팬을 위한 연결 토큰 준비
     */
    private ConnectionObjectDto prepareNextFanConnection(Long eventId, String artistUuid, String sessionId) {
        try {
            String upcomingFanUuid = meetingRoomQueueService.getFirstFanInArtistQueue(eventId, artistUuid);
            if (upcomingFanUuid != null) {
                ConnectionObjectDto connection = openViduClient.createConnection(
                        sessionId,
                        ROLE_PUBLISHER,
                        upcomingFanUuid,
                        UserType.FAN.name()
                );
                fanStatusService.updateFanOnlyConnectionId(upcomingFanUuid, connection.getConnectionId());
                log.info("팬 토큰 생성 완료 - fanUuid: {}", upcomingFanUuid);
                return connection;
            }
        } catch (Exception e) {
            log.error("팬 토큰 생성 중 오류 발생 - eventId: {}, artistUuid: {}, error: {}", eventId, artistUuid, e.getMessage(), e);
            throw new BaseException(BaseResponseStatus.INTERNAL_SERVER_ERROR);
        }
        return null;
    }

    /**
     * 현재 팬을 다음 아티스트 대기 큐로 이동
     */
    private void moveFanNextArtistWaitingQueue(Long eventId, String fanUuid, FanStatusDto fanStatusDto) {
        if(fanStatusDto.getNextArtistUuid() == null) {
            // 마지막 아티스트, 행사 종료
            log.info("마지막 아티스트. fanUuid: {}",fanUuid);
            return;
        } else {
            // 다음 대기 큐에 팬 추가
            meetingRoomQueueService.addFanToArtistQueue(eventId, fanStatusDto.getNextArtistUuid(), fanUuid);
        }

    }



    private Runnable runBreakTimeEnd(String sessionId) {
        return null;
    }
}
