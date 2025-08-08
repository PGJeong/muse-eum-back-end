//package com.muse_eum.app.room.util;
//
//import com.muse_eum.app.common.entity.BaseResponseStatus;
//import com.muse_eum.app.common.enums.SessionStatus;
//import com.muse_eum.app.common.enums.UserType;
//import com.muse_eum.app.common.exception.BaseException;
//import com.muse_eum.app.common.openvidu.OpenViduClient;
//import com.muse_eum.app.common.openvidu.dto.ConnectionObjectDto;
//import com.muse_eum.app.common.redis.dto.FanStatusDto;
//import com.muse_eum.app.common.redis.service.*;
//import com.muse_eum.app.common.scheduler.VideoSessionScheduler;
//import com.muse_eum.app.room.service.RoomService;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.redisson.api.RLock;
//import org.redisson.api.RedissonClient;
//import org.springframework.stereotype.Component;
//
//import java.util.Optional;
//import java.util.concurrent.TimeUnit;
//
//@Component
//@RequiredArgsConstructor
//@Slf4j
//public class FanWaitingQueueHelper {
//    private final RedissonClient redissonClient;
//    private final OpenViduClient openViduClient;
//
//    private final WaitingRoomQueueServiceImpl waitingRoomQueueService;
//    private final MeetingRoomQueueService meetingRoomQueueService;
//    private final VideoSessionService videoSessionService;
//    private final VideoSessionIdListService videoSessionIdListService;
//    private final FanStatusService fanStatusService;
//    private final RoomService roomService;
//
//    private final VideoSessionScheduler videoSessionScheduler;
//
//    private static final String ROLE_PUBLISHER = "PUBLISHER";
//
//
//    /**
//     * 다음 팬을 세션에 연결하는 로직을 처리합니다.
//     * 락을 걸고 다음 팬을 pop하여 토큰 생성 및 스케줄링을 진행합니다.
//     *
//     * @param eventId 이벤트 ID
//     * @param artistUuid 아티스트 UUID
//     * @param sessionId OpenVidu 세션 ID
//     * @param breakTime 다음 팬 입장 전 휴식 시간(초)
//     */
//    public void processNextFan(Long eventId, String artistUuid, String sessionId, int breakTime) {
//        try {
//
//            String lockKey = "fan-turn-lock:" + eventId + ":" + artistUuid;
//            RLock lock = redissonClient.getLock(lockKey);
//            boolean acquired = false;
//
//            try {
//                // ❶ 최대 5초 대기, 1초 뒤 자동 해제(lease) – 필요에 따라 조절
//                acquired = lock.tryLock(5, 1, TimeUnit.SECONDS);
//                if (!acquired) {
//                    log.warn("락 획득 실패 – 다른 노드가 처리 중, eventId={}, artistUuid={}", eventId, artistUuid);
//                    /* ❷ WAITING 상태로 업데이트 */
//                    videoSessionService.updateVideoSessionStatus(eventId, artistUuid, SessionStatus.WAITING);
//                    return;
//                }
//                // 대기 큐에서 다음 팬 uuid 조회 및 삭제
//                String nextFanUuid = meetingRoomQueueService.popFanFromQueue(eventId, artistUuid);
//                if (nextFanUuid == null) {
//                    log.info("대기 중인 팬이 없음 - 세션 대기 상태로 변경");
//                    videoSessionService.updateVideoSessionStatus(eventId, artistUuid, SessionStatus.WAITING);
//                    return;
//                }
//                // 다음 팬 상태 확인
//                Optional<FanStatusDto> nextFanStatus = fanStatusService.getFanStatus(nextFanUuid);
//                if (nextFanStatus.isEmpty()) {
//                    log.error("해당 팬 상태가 없음 - eventId: {}, nextFanUuid: {}", eventId, nextFanUuid);
//                    throw new BaseException(BaseResponseStatus.REDIS_CONNECTION_ERROR);
//                }
//
//                // 팬 입장 토큰 생성
//                ConnectionObjectDto nextFanConnection = prepareFanConnection(sessionId, nextFanUuid);
//                fanStatusService.updateFanOnlyConnection(nextFanUuid, nextFanConnection.getConnectionId(), nextFanConnection.getToken());
//
//                // TODO: 아티스트에게 다음 팬 정보 sse로 보내야 해요
//
//                // 휴식 시간 후 다음 팬 입장 스케줄링
//                videoSessionScheduler.scheduleNextFanToken(eventId, artistUuid, nextFanUuid, sessionId, breakTime);
//
//                log.info("다음 팬 처리 완료 - nextFanUuid: {}", nextFanUuid);
//            } catch (Exception e) {
//                log.error("다음 팬 처리 중 오류 발생", e);
//            }  finally {
//                if (acquired && lock.isHeldByCurrentThread()) {
//                    lock.unlock();
//                }
//            }
//        } catch (Exception e) {
//            log.error("다음 팬 처리 중 오류 발생", e);
//        }
//    }
//
//
//    /**
//     * OpenVidu 세션에 팬을 위한 연결 토큰을 생성하고 반환합니다.
//     *
//     * @param sessionId 세션 ID
//     * @param fanUuid 팬 UUID
//     * @return 팬을 위한 OpenVidu 연결 객체
//     */
//    public ConnectionObjectDto prepareFanConnection(String sessionId, String fanUuid) {
//        try {
////            String upcomingFanUuid = meetingRoomQueueService.getFirstFanInArtistQueue(eventId, artistUuid);
//            ConnectionObjectDto connection = openViduClient.createConnection(
//                    sessionId,
//                    ROLE_PUBLISHER,
//                    fanUuid,
//                    UserType.FAN.name()
//            );
//            fanStatusService.updateFanOnlyConnection(fanUuid, connection.getConnectionId(), connection.getToken());
//            log.info("팬 토큰 생성 완료 - fanUuid: {}", fanUuid);
//            return connection;
//        } catch (Exception e) {
//            log.error("팬 토큰 생성 중 오류 발생 - sessionId: {}, fanUuid: {}, error: {}", sessionId, fanUuid, e.getMessage(), e);
//            throw new BaseException(BaseResponseStatus.INTERNAL_SERVER_ERROR);
//        }
//    }
//
//}
