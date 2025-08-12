package com.muse_eum.app.room.service;

import com.muse_eum.app.auth.repository.UserRepository;
import com.muse_eum.app.common.openvidu.OpenViduClient;
import com.muse_eum.app.common.openvidu.dto.ConnectionObjectDto;
import com.muse_eum.app.common.openvidu.dto.SessionObjectDto;
import com.muse_eum.app.common.domain.Event;
import com.muse_eum.app.common.domain.EventArtist;
import com.muse_eum.app.common.domain.EventFan;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.enums.SessionStatus;
import com.muse_eum.app.common.enums.UserType;
import com.muse_eum.app.common.exception.BaseException;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.common.redis.dto.FanStatusDto;
import com.muse_eum.app.common.redis.dto.VideoSessionDto;
import com.muse_eum.app.common.redis.dto.WaitingRoomSessionDto;
import com.muse_eum.app.common.redis.service.*;
import com.muse_eum.app.common.repository.EventArtistRepository;
import com.muse_eum.app.common.scheduler.VideoSessionScheduler;
import com.muse_eum.app.event.repository.EventRepository;
import com.muse_eum.app.common.repository.EventFansRepository;
import com.muse_eum.app.room.dto.SessionDto;
import com.muse_eum.app.room.dto.SessionResponseDto;
import com.muse_eum.app.room.dto.response.WaitingRoomResponseDto;
import io.lettuce.core.RedisConnectionException;
import java.util.*;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomServiceImpl implements RoomService {
    // jpaRepository
    private final EventRepository eventRepository;
    private final EventArtistRepository eventArtistRepository;
    private final EventFansRepository eventFansRepository;
    private final UserRepository userRepository;

    //redis service
    private final VideoSessionService videoSessionService;
    private final FanStatusService fanStatusService;
    private final WaitingRoomSessionService waitingRoomSessionService;
    private final WaitingRoomQueueServiceImpl waitingRoomQueueService;
    private final MeetingRoomQueueService meetingRoomQueueService;
    private final VideoSessionIdListService videoSessionIdListService;
    private final FinishedFansService finishedFansService;

    // openvidu
    private final OpenViduClient openViduClient;

    private final VideoSessionScheduler videoSessionScheduler;

    private final int BREAK_TIME_SEC = 3;

    private final String ROLE_PUBLISHER = "PUBLISHER";
    private final String ROLE_SUBSCRIBER = "SUBSCRIBER";


    @Override
    public SessionResponseDto createEventSession(Long eventId, String managerUuid) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_EVENT));

        if (!event.getManagerUuid().equals(managerUuid)) {
            throw new BaseException(BaseResponseStatus.FORBIDDEN_EVENT);
        }
        // 행사 참여 아티스트 목록 조회
        List<EventArtist> artists = eventArtistRepository.findByEventIdOrderByArtistOrderAsc(eventId);
        log.info("eventId: {} , 행사 참여 아티스트 : {}, 총 {}명", eventId, artists.stream()
                .map(EventArtist::getArtistUuid)
                .collect(Collectors.joining(", ")), artists.size());
        List<SessionDto> rooms = new ArrayList<>();

        // 각 아티스트에 대한 세션 생성 및 Redis 저장
        for (EventArtist artist : artists) {
            userRepository.findByUuid(artist.getArtistUuid()).ifPresentOrElse(artistInfo ->
                            rooms.add(createAndStoreSession(eventId, artist, artistInfo.getName())),
                    () -> rooms.add(createAndStoreSession(eventId, artist, "artist")));
        }
        return new SessionResponseDto(event, rooms);
    }

    @Override
    public WaitingRoomResponseDto createWaitingRoom(Long eventId, String managerUuid) {
        finishedFansService.clearAllFinished(eventId);
        // 매니저가 주관한 행사가 맞는지, 행사가 존재하는지 확인
        boolean isValidateEvent = eventRepository.existsByIdAndManagerUuid(eventId, managerUuid);
        if(!isValidateEvent) {
            log.warn("잘못된 접근: 사용자가 생성한 이벤트가 아님: eventId: {}" , eventId);
            throw new BaseException(BaseResponseStatus.FORBIDDEN_EVENT);
        }

        String waitingSessionId = RedisKeyGenerator.generateWaitingRoomSessionKey(eventId);

        try {
            SessionObjectDto sessionDto = openViduClient.getSession(waitingSessionId); // openvidu에 세션 정보 조회
            Optional<WaitingRoomSessionDto> sessionInfo = waitingRoomSessionService.getWaitingRoomSession(eventId); // redis에서 세션 정보 조회
            if(sessionInfo.isPresent()) {  // Redis 세션이 이미 존재할 때 (openvidu에는 존재)
                ConnectionObjectDto connection = openViduClient.createConnection(waitingSessionId, ROLE_PUBLISHER, managerUuid, UserType.MANAGER.name());
                return WaitingRoomResponseDto.builder()
                        .connection(connection)
                        .waitingRoomInfo(sessionInfo.get())
                        .build();
            } else { // Redis 세션이 없을 때 (openvidu에는 존재)
                ConnectionObjectDto connection = openViduClient.createConnection(waitingSessionId, ROLE_PUBLISHER, managerUuid, UserType.MANAGER.name());
                WaitingRoomSessionDto waitingRoomSessionDto = WaitingRoomSessionDto.active(eventId, managerUuid, waitingSessionId);
                waitingRoomSessionService.createWaitingRoomSession(eventId, waitingRoomSessionDto);
                return WaitingRoomResponseDto.builder()
                        .connection(connection)
                        .waitingRoomInfo(waitingRoomSessionDto)
                        .build();
            }
        } catch(WebClientResponseException.NotFound e) {
            // openvidu에 세션 정보가 없을 때
            try {
                // OpenVidu 대기실 세션 생성
                SessionObjectDto newWaitingRoomSession = openViduClient.createSession(waitingSessionId);
                // 매니저 세션 연결 토큰 요청
                ConnectionObjectDto connection = openViduClient.createConnection(waitingSessionId, ROLE_PUBLISHER, managerUuid, UserType.MANAGER.name());
                // Redis에 대기실 세션 생성
                WaitingRoomSessionDto waitingRoomSessionDto = WaitingRoomSessionDto.active(eventId, managerUuid, waitingSessionId);
                waitingRoomSessionService.createWaitingRoomSession(eventId, waitingRoomSessionDto);

                return WaitingRoomResponseDto.builder()
                        .connection(connection)
                        .waitingRoomInfo(waitingRoomSessionDto)
                        .build();
            } catch(WebClientResponseException we) {
                log.error("Create waiting room failed (BaseException). eventId={}, sessionId={}, {}",
                        eventId, waitingSessionId, we.getResponseBodyAsString());
                throw e;
            }
            catch(RuntimeException re) {
                log.error("Create waiting room failed (Runtime). eventId={}, sessionId={}",
                        eventId, waitingSessionId, re);
                throw re;
            }
        }
    }

    @Override
    public ConnectionObjectDto createArtistConnectionToken(Long eventId, String artistUuid) {
        VideoSessionDto sessionDto = videoSessionService
                .getVideoSession(eventId, artistUuid)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_SESSION));
        try {
            ConnectionObjectDto connection = openViduClient.createConnection(sessionDto.getRoomId(),ROLE_PUBLISHER, artistUuid, UserType.ARTIST.name());
            // Redis 상태 업데이트
            // 세션 상태 변경과 아티스트 입장 후 활성화 시간은 webhook으로 실제 세션에 입장했을 때 변경한다.
    //        sessionDto.setStatus(SessionStatus.ACTIVE);
            sessionDto.setArtistConnectionId(connection.getConnectionId());  // 필요 시 저장
//            sessionDto.setCreatedAt(connection.getCreateAt().toString());
            videoSessionService.updateVideoSession(eventId, artistUuid, sessionDto);

            log.info("Artist {} joined session {} (event {})", artistUuid, sessionDto.getRoomId(), eventId);
            return connection;

        } catch(RedisConnectionException e) {
            log.error("Create waiting room failed (Redis). eventId={}, sessionId={}",
                    eventId, sessionDto.getRoomId(), e);
            throw new BaseException(BaseResponseStatus.REDIS_CONNECTION_ERROR);
        } catch(RuntimeException e) {
            log.error("Create waiting room failed (Runtime). eventId={}, sessionId={}",
                    eventId, sessionDto.getRoomId(), e);
            throw e;
        }
    }

    @Override
    public ConnectionObjectDto createFanConnectionToken(Long eventId, String artistUuid,String fanUuid) {
        VideoSessionDto sessionDto = videoSessionService
                .getVideoSession(eventId, artistUuid)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_SESSION));
        try {
            // connection token 요청
            ConnectionObjectDto connection = openViduClient.createConnection(sessionDto.getRoomId(),ROLE_PUBLISHER, fanUuid, UserType.FAN.name());
            String token = connection.getToken();

            // redis 상태 업데이트
            FanStatusDto fanStatus = FanStatusDto.builder()
                    .currentMeetingSession(sessionDto.getRoomId())
                    .currentArtistUuid(artistUuid)
                    .build();

            // 세션 상태와 입장 후 활성화 시간은 웹훅으로 실제 세션에 입장했을 때 변경
            return connection;
        } catch(RedisConnectionException e) {
            log.error("Create waiting room failed (Redis). eventId={}, sessionId={}",
                    eventId, sessionDto.getRoomId(), e);
            throw new BaseException(BaseResponseStatus.REDIS_CONNECTION_ERROR);
        } catch(RuntimeException e) {
            log.error("Create waiting room failed (Runtime). eventId={}, sessionId={}",
                    eventId, sessionDto.getRoomId(), e);
            throw e;
        }
    }

    @Override
    public ConnectionObjectDto createFanConnectionTokenInWaitingroom(Long eventId, String fanUuid) {
        // 세션 존재 여부 확인
        WaitingRoomSessionDto waitingRoom = waitingRoomSessionService.getWaitingRoomSession(eventId)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_SESSION));

        // 팬의 이벤트 참가 여부 확인
        EventFan eventFan = eventFansRepository.findByFanUuidAndEventId(fanUuid, eventId);
        if(eventFan == null) {
            throw new BaseException(BaseResponseStatus.FORBIDDEN_EVENT);
        }

        boolean addToQueue = false;
        try {
            // **추가: OpenVidu 세션 존재 여부 확인**
            String waitingRoomId = waitingRoom.getWaitingRoomId();
            try {
                // 세션이 존재하는지 먼저 확인
                openViduClient.getSession(waitingRoomId);
            } catch (WebClientResponseException.NotFound e) {
                log.warn("OpenVidu 세션이 존재하지 않음, sessionId={}", waitingRoomId);
                throw new BaseException(BaseResponseStatus.NO_EXIST_SESSION);
            }

            // openvidu - connection 연결 요청 후 토큰 받아오기
            ConnectionObjectDto connection = openViduClient.createConnection(
                    waitingRoomId,
                    ROLE_PUBLISHER,
                    fanUuid,
                    UserType.FAN.name()
            );

            // redis 작업
            waitingRoomQueueService.addFanToQueue(eventId, fanUuid, eventFan.getFanOrder()); // 팬 대기실 큐에 추가
            addToQueue = true;

            // 팬 상태에 첫 번째 아티스트 저장
            String firstVideoSessionKey = videoSessionIdListService.getFirstVideoSessionKey(eventId);
            Optional<VideoSessionDto> firstVideoSessionOptional = videoSessionService.getVideoSession(firstVideoSessionKey);
            if(firstVideoSessionOptional.isEmpty()) {
                log.error("첫 번째 영상 통화 세션이 존재하지 않음: eventId: {}, video sessionkey: {}", eventId, firstVideoSessionKey);
            }

            VideoSessionDto firstVideoSession = firstVideoSessionOptional.get();
            FanStatusDto fanStatusDto = FanStatusDto.setFanStatusEnteredWaitingRoom(
                    firstVideoSession.getArtistUuid(),
                    firstVideoSession.getArtistName(),
                    eventFan.getFanOrder(),
                    connection.getConnectionId()
            );
            fanStatusService.updateFanStatus(fanUuid, fanStatusDto); // 팬 상태 변경

            return connection;

        } catch(WebClientResponseException.NotFound e) {
            log.error("OpenVidu 세션을 찾을 수 없음: eventId={}, sessionId={}", eventId, waitingRoom.getWaitingRoomId(), e);
            throw new BaseException(BaseResponseStatus.NO_EXIST_SESSION);
        } catch(RedisConnectionException e) {
            log.error("Create waiting room failed (Redis). eventId={}, sessionId={}", eventId, waitingRoom.getWaitingRoomId(), e);
            throw new BaseException(BaseResponseStatus.REDIS_CONNECTION_ERROR);
        } catch(RuntimeException e) {
            log.error("대기실 입장 중 오류 발생 : {}", e.getMessage());
            if(addToQueue) waitingRoomQueueService.removeFanFromQueue(eventId, fanUuid);
            throw e;
        }
    }

    @Override
    public void CloseEventSession(Long eventId, String managerUuid) {
        videoSessionIdListService.deleteVideoSessionIdListAll(eventId);
        boolean isValidateEvent = eventRepository.existsByIdAndManagerUuid(eventId, managerUuid);
        if(!isValidateEvent) {
            log.warn("잘못된 접근: 사용자가 생성한 이벤트가 아님: eventId: {}" , eventId);
            throw new BaseException(BaseResponseStatus.FORBIDDEN_EVENT);
        }

        List<EventArtist> eventArtists = eventArtistRepository.findByEventIdOrderByArtistOrderAsc(eventId);
        for(EventArtist artist: eventArtists) {
            closeSession(eventId, artist.getArtistUuid());
        }
        log.info("행사에 참여한 각 아티스트 세션 종료 완료 eventId: {}", eventId);
    }

    @Override
    public void CloseWaitingRoomSession(Long eventId, String managerUuid) {
        boolean isValidateEvent = eventRepository.existsByIdAndManagerUuid(eventId, managerUuid);
        if(!isValidateEvent) {
            log.warn("잘못된 접근: 사용자가 생성한 이벤트가 아님: eventId: {}" , eventId);
            throw new BaseException(BaseResponseStatus.FORBIDDEN_EVENT);
        }
        // REDIS에 해당 대기실 세션이 있는 경우
//        WaitingRoomSessionDto waitingRoomSession = waitingRoomSessionService.getWaitingRoomSession(eventId)
//                .orElseThrow(() -> {
//                    log.warn("대기실 세션 종료 중, 해당 대기실 세션이 존재하지 않습니다. eventId: {}, managerUuid: {}", eventId, managerUuid);
//                    throw new BaseException(BaseResponseStatus.NO_EXIST_SESSION);
//                });
        try {
            String sessionId = RedisKeyGenerator.generateWaitingRoomSessionKey(eventId);
            openViduClient.closeSession(sessionId);
        } catch(RuntimeException e) {
            log.error("Internal Server error: {}", e.getMessage(), e);
            throw e;
        } finally {
            waitingRoomSessionService.deleteWaitingRoomSession(eventId);
            waitingRoomQueueService.deleteWaitingRoomQueue(eventId);
        }
    }

    private boolean isSessionExistsInOpenVidu(String sessionId) {
        try {
            SessionObjectDto session = openViduClient.getSession(sessionId);
            return session != null;

        } catch (Exception e) {
            // 세션이 없거나 이미 종료된 경우 예외 발생
            log.warn("OpenVidu 세션 존재 확인 실패 (세션이 없거나 종료됨): sessionId: {}, error: {}",
                    sessionId, e.getMessage());
            return false;
        }
    }

    private void closeSession(Long eventId, String artistUuid) {
//       VideoSessionDto session = videoSessionService.getVideoSession(eventId, artistUuid).orElseThrow(() -> {
//                    log.info("세션 종료 중, 해당 세션이 존재하지 않습니다. eventId: {}, artistUuid: {}", eventId, artistUuid);
//                    throw new BaseException(BaseResponseStatus.NO_EXIST_SESSION);
//                });
       try {
            String sessionId = RedisKeyGenerator.generateVideoSessionKey(eventId, artistUuid);
//           String sessionId = session.getRoomId();
           if (isSessionExistsInOpenVidu(sessionId)) {
               log.info("OpenVidu에서 세션 발견, 종료 진행: sessionId: {}", sessionId);
               openViduClient.closeSession(sessionId); // openvidu 세션 종료
               log.info("OpenVidu 세션 종료 완료: sessionId: {}", sessionId);
           } else {
               log.info("OpenVidu에서 세션이 이미 종료되었거나 존재하지 않음: sessionId: {}", sessionId);
           }
       } catch(RuntimeException e) {
           log.error("Internal Server error: {}", e.getMessage(), e);
           throw e;
       } finally {
           videoSessionService.deleteVideoSession(eventId, artistUuid); // REDIS 세션 정보 삭제
           meetingRoomQueueService.deleteArtistQueue(eventId, artistUuid);
           log.info("REDIS 세션 정보 삭제 완료: eventId: {}, artistUuid: {}", eventId, artistUuid);
       }
    }

    private SessionDto createAndStoreSession(Long eventId, EventArtist artist, String artistName) {
        // 세션 ID 생성
        String sessionId = RedisKeyGenerator.generateVideoSessionKey(eventId, artist.getArtistUuid());
        try {
            // OpenVidu 세션 생성
            SessionObjectDto newSession = openViduClient.createSession(sessionId);
            // Redis에 세션 저장
            VideoSessionDto sessionDto = VideoSessionDto.builder()
                    .roomId(sessionId)
                    .eventId(eventId)
                    .artistUuid(artist.getArtistUuid())
                    .artistName(artistName)
                    .status(SessionStatus.WAITING)
                    .createdAt(newSession.getCreatedAt().toString())
//                    .recording(newSession.getRecording())
                    .build();
            videoSessionService.createVideoSession(eventId, artist.getArtistUuid(), sessionDto);
            videoSessionIdListService.addKeyToList(eventId, sessionId);
            // 리턴할 dto 값 생성
            return SessionDto.builder()
                    .roomId(sessionId)
                    .artistUuid(artist.getArtistUuid())
                    .order(artist.getArtistOrder())
                    .build();
        } catch(RedisConnectionException e) {
            log.error("Create waiting room failed (Redis). eventId={}, sessionId={}",
                    eventId, sessionId, e);
            throw new BaseException(BaseResponseStatus.REDIS_CONNECTION_ERROR);
        } catch(RuntimeException e) {
            log.error("Create waiting room failed (Runtime). eventId={}, sessionId={}",
                    eventId, sessionId, e);
            throw e;
        }
    }

    public void startEnterArtistSessions(Long eventId, String managerUuid) {
        String firstSessionKey = videoSessionIdListService.getFirstVideoSessionKey(eventId);
        VideoSessionDto session = videoSessionService
                .getVideoSession(firstSessionKey)
                .orElseThrow(() -> {
                    log.warn("아티스트 팬 세션 입장 중 비디오 세션 데이터가 redis에 없음"); 
                    throw new BaseException(BaseResponseStatus.NO_EXIST_SESSION);
                });

        if(session.getStatus() != SessionStatus.WAITING) {
                log.warn("세션이 WAITING 상태가 아님: eventId={}, artist={}, status={}",
                    eventId, session.getArtistName(), session.getStatus());
                return;
            }

        // 2. WaitingRoom → 첫 아티스트 큐로 팬 한 명 공급
        String fedFan = videoSessionScheduler.feedFirstArtistIfNeeded(eventId, session.getArtistUuid(), BREAK_TIME_SEC);

        if(fedFan == null) {
            log.info("행사 시작 시 WaitingRoom에 팬이 없음: eventId={}", eventId);
        } else {
            log.info("[RoomServiceImpl ] 행사 시작: 첫 팬 {} 을 {} : {} 큐로 이동 완료", fedFan, session.getArtistName(), session.getArtistUuid());
        }
    }
}
