//package com.muse_eum.app.room.service;
//
//import com.muse_eum.app.common.entity.BaseResponseStatus;
//import com.muse_eum.app.common.enums.SessionStatus;
//import com.muse_eum.app.common.enums.UserType;
//import com.muse_eum.app.common.exception.BaseException;
//import com.muse_eum.app.common.openvidu.OpenViduClient;
//import com.muse_eum.app.common.openvidu.dto.ConnectionObjectDto;
//import com.muse_eum.app.common.redis.RedisKeyGenerator;
//import com.muse_eum.app.common.redis.dto.FanStatusDto;
//import com.muse_eum.app.common.redis.dto.VideoSessionDto;
//import com.muse_eum.app.common.redis.service.*;
//import com.muse_eum.app.common.scheduler.VideoSessionScheduler;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.redisson.api.RLock;
//import org.redisson.api.RedissonClient;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//import java.util.Optional;
//import java.util.concurrent.TimeUnit;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class FanWaitingQueueServiceImpl implements FanWaitingQueueService{
//    private final WaitingRoomQueueServiceImpl waitingRoomQueueService;
//    private final MeetingRoomQueueService meetingRoomQueueService;
//    private final VideoSessionService videoSessionService;
//    private final VideoSessionIdListService videoSessionIdListService;
//    private final FanStatusService fanStatusService;
//
//
//    private static final int BREAK_TIME = 10;
//
//    public String feedFirstArtistIfNeeded(Long eventId, String firstArtistUuid, int breakSec) {
//        String waitingRoomQueueKey = RedisKeyGenerator.generateWaitingRoomQueueKey(eventId);
//        String artistKey  = RedisKeyGenerator.generateMeetingRoomQueueKey(eventId, firstArtistUuid);
//
////       WaitingRoom에서 팬 LPOP */
//        String firstFanUuid = waitingRoomQueueService.popFanFromWaitingRoomQueue(eventId);
//        if (firstFanUuid == null) {
//            return null;  // 대기실이 비어 있음
//        }
//        // Artist 세션 대기 큐에 삽입
//        meetingRoomQueueService.addFanToArtistQueue(eventId, firstArtistUuid, firstFanUuid);
//
////        크기 확인 – 첫 팬인지 판단
//        Long size = meetingRoomQueueService.getMeetingQueueSize(eventId, firstArtistUuid);
//        if (size != null && size == 1) {       // 0 → 1 로 변했을 때만
//            videoSessionScheduler.startIfIdle(
//                    eventId,
//                    firstArtistUuid,
//                    breakSec);
//        }
//
//        log.info("WaitingRoom → ArtistQueue 이동 완료: fanUuid={}, artist={}, queueSize={}",
//                firstFanUuid, firstArtistUuid, size);
//        return firstFanUuid;
//    }
//
//    /**
//     * 현재 팬을 다음 아티스트 대기 큐로 이동
//     */
//    public void moveFanNextArtistWaitingQueue(Long eventId, String fanUuid, FanStatusDto fanStatusDto) {
//        String nxtArtistUuid = fanStatusDto.getNextArtistUuid();
//        if(nxtArtistUuid == null) {
//            // 마지막 아티스트, 행사 종료
//            fanStatusService.deleteFanStatus(fanUuid);
//            log.info("마지막 아티스트. fanUuid: {}",fanUuid);
//
////            if(isEventFinished(eventId)) {
////                // 이벤트 종료
////                roomService.
////            }
//            return;
//        } else {
//            // 다음 대기 큐에 팬 추가
//            VideoSessionDto nextVideoSession = videoSessionService
//                    .getVideoSession(eventId, nxtArtistUuid)
//                    .orElseThrow(() -> {
//                        log.error("다음 아티스트 세션 상태 없음: eventId {}, fanStatus {}, nextArtist: {}", eventId, fanStatusDto.toString(), fanStatusDto.getNextArtistName());
//                        throw new BaseException(BaseResponseStatus.NO_EXIST_SESSION);
//                    });
//            meetingRoomQueueService.addFanToArtistQueue(eventId, nxtArtistUuid, fanUuid);
//            Long queueSize = meetingRoomQueueService.getMeetingQueueSize(eventId, nxtArtistUuid);
//            if(queueSize == 1) {
////                첫 팬이라면 (세션 상태는 startIfIdle에서 체크)
//                videoSessionScheduler.startIfIdle(eventId, nxtArtistUuid, BREAK_TIME);
//            }
//        }
//    }
//
//
//    public boolean isEventFinished(Long eventId) {
//        long waitingSize = waitingRoomQueueService.getWaitingRoomQueueSize(eventId);
//        if (waitingSize > 0) return false;
//
//        List<String> videoSessionIdList = videoSessionIdListService.getVideoSessionIdList(eventId);
//
//        for (String sessionId : videoSessionIdList) {
//            VideoSessionDto session = videoSessionService.getVideoSession(sessionId)
//                    .orElseThrow(() -> new IllegalStateException("세션이 존재하지 않음"));
//            Long meetingRoomQueueSize = meetingRoomQueueService.getMeetingQueueSize(eventId, session.getArtistUuid());
//            if (meetingRoomQueueSize > 0) return false;
//        }
//
//        return true;
//    }
//}
