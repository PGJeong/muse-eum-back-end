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
import jakarta.transaction.Transactional;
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
    private final VideoSessionIdListService videoSessionIdListService;
    private final MeetingRoomQueueService meetingRoomQueueService;

    // openvidu
    private final OpenViduClient openViduClient;

    private final VideoSessionScheduler videoSessionScheduler;

    private final int BREAK_TIME_SEC = 10;

    private final String ROLE_PUBLISHER = "PUBLISHER";
    private final String ROLE_SUBSCRIBER = "SUBSCRIBER";

    @Override
    @Transactional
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
    @Transactional
    public WaitingRoomResponseDto createWaitingRoom(Long eventId, String managerUuid) {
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
                throw new BaseException(BaseResponseStatus.OPENVIDU_API_ERROR);
            }
            catch(RuntimeException re) {
                log.error("Create waiting room failed (Runtime). eventId={}, sessionId={}",
                        eventId, waitingSessionId, re);
                throw new BaseException(BaseResponseStatus.INTERNAL_SERVER_ERROR);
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
            sessionDto.setCreatedAt(connection.getCreateAt());
            videoSessionService.updateVideoSession(eventId, artistUuid, sessionDto);

            log.info("Artist {} joined session {} (event {})", artistUuid, sessionDto.getRoomId(), eventId);
            return connection;

        } catch(WebClientResponseException e) {
            log.error("Create waiting room failed (BaseException). eventId={}, sessionId={},\n error: {}",
                    eventId, sessionDto.getRoomId(), e.getResponseBodyAsString());
            throw new BaseException(BaseResponseStatus.OPENVIDU_API_ERROR);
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
        } catch(WebClientResponseException e) {
            log.error("Create connection for fan failed (BaseException). eventId={}, sessionId={},\n error: {}",
                    eventId, sessionDto.getRoomId(), e.getResponseBodyAsString());
            throw new BaseException(BaseResponseStatus.OPENVIDU_API_ERROR);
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
            // 외부 시스템 호출 (openvidu, redis) - 예외 발생 시
            // openvidu - connection 연결 요청 후 토큰 받아오기
            ConnectionObjectDto connection = openViduClient.createConnection(waitingRoom.getWaitingRoomId(), ROLE_PUBLISHER, fanUuid, UserType.FAN.name());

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
            FanStatusDto fanStatusDto = FanStatusDto.setFanStatusEnteredWaitingRoom(firstVideoSession.getArtistUuid(), firstVideoSession.getArtistName(), eventFan.getFanOrder());
            fanStatusService.updateFanStatus(fanUuid, fanStatusDto); // 팬 상태 변경

            return connection;

        } catch(WebClientResponseException e) {
            log.error("Create waiting room token for fan is failed (BaseException). eventId={}, sessionId={},\n error: {}",
                    eventId, waitingRoom.getWaitingRoomId(), e.getResponseBodyAsString());
            throw new BaseException(BaseResponseStatus.OPENVIDU_API_ERROR);
        } catch(RedisConnectionException e) {
            log.error("Create waiting room failed (Redis). eventId={}, sessionId={}",
                    eventId, waitingRoom.getWaitingRoomId(), e);
            throw new BaseException(BaseResponseStatus.REDIS_CONNECTION_ERROR);
        } catch(RuntimeException e) {
            log.error("대기실 입장 중 오류 발생 : {}", e.getMessage());
            if(addToQueue) waitingRoomQueueService.removeFanFromQueue(eventId, fanUuid);
            throw new BaseException(BaseResponseStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public void CloseEventSession(Long eventId, String managerUuid) {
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
        waitingRoomSessionService.getWaitingRoomSession(eventId).ifPresentOrElse(
                session -> {
                    try {
                        openViduClient.closeSession(session.getWaitingRoomId());
                        waitingRoomSessionService.deleteWaitingRoomSession(eventId);
                        waitingRoomQueueService.deleteWaitingRoomQueue(eventId);
                    } catch (WebClientResponseException.NotFound e) {        // 404: 이미 종료 또는 존재하지 않음
                        log.warn("종료하려는 세션이 존재하지 않음(404): status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString(), e);
                        throw new BaseException(BaseResponseStatus.OPENVIDU_SESSION_NOT_FOUND);
                    } catch (WebClientResponseException.Forbidden e) {       // 403: 세션이 이미 closed 상태
                        log.warn("세션이 이미 닫혀 있거나 권한 없음(403): status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString(), e);
                        throw new BaseException(BaseResponseStatus.OPENVIDU_SESSION_FORBIDDEN);
                    } catch (WebClientResponseException e) {                 // 기타 4xx/5xx
                        log.error("OpenVidu 세션 종료 실패: status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString(), e);
                        throw new BaseException(BaseResponseStatus.OPENVIDU_API_ERROR);
                    } catch(RuntimeException e) {
                        log.error("Internal Server error: {}", e.getMessage(), e);
                        throw new BaseException(BaseResponseStatus.INTERNAL_SERVER_ERROR);
                    }
                },
                () ->  log.warn("대기실 세션 종료 중, 해당 대기실 세션이 존재하지 않습니다. eventId: {}, managerUuid: {}", eventId, managerUuid)
        );
    }

    private void closeSession(Long eventId, String artistUuid) {
        videoSessionService.getVideoSession(eventId, artistUuid).ifPresentOrElse(
                session -> {
                    try {
                        String sessionId = session.getRoomId();
                        openViduClient.closeSession(sessionId); // openvidu 세션 종료
                    } catch (WebClientResponseException.NotFound e) {        // 404: 이미 종료 또는 존재하지 않음
                        log.warn("종료하려는 세션이 존재하지 않음(404): status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString(), e);
                        throw new BaseException(BaseResponseStatus.OPENVIDU_SESSION_NOT_FOUND);
                    } catch (WebClientResponseException.Forbidden e) {       // 403: 세션이 이미 closed 상태
                        log.warn("세션이 이미 닫혀 있거나 권한 없음(403): status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString(), e);
                        throw new BaseException(BaseResponseStatus.OPENVIDU_SESSION_FORBIDDEN);
                    } catch (WebClientResponseException e) {                 // 기타 4xx/5xx
                        log.error("OpenVidu 세션 종료 실패: status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString(), e);
                        throw new BaseException(BaseResponseStatus.OPENVIDU_API_ERROR);
                    } catch(RuntimeException e) {
                        log.error("Internal Server error: {}", e.getMessage(), e);
                        throw new BaseException(BaseResponseStatus.INTERNAL_SERVER_ERROR);
                    } finally {
                        videoSessionService.deleteVideoSession(eventId, artistUuid); // REDIS 세션 정보 삭제
                        log.info("REDIS 세션 정보 삭제 완료: eventId: {}, artistUuid: {}", eventId, artistUuid);
                    }
                },
                () ->  log.info("세션 종료 중, 해당 세션이 존재하지 않습니다. eventId: {}, artistUuid: {}", eventId, artistUuid)
        );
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
                    .createdAt(newSession.getCreatedAt())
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
        } catch(WebClientResponseException e) {
            log.error("Create waiting room failed (BaseException). eventId={}, sessionId={},\n error: {}",
                    eventId, sessionId, e.getResponseBodyAsString());
            throw new BaseException(BaseResponseStatus.OPENVIDU_API_ERROR);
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
                .orElseThrow(() -> new IllegalStateException("세션이 존재하지 않음"));

        if(session.getStatus() != SessionStatus.WAITING) {
                log.warn("세션이 WAITING 상태가 아님: eventId={}, artist={}, status={}",
                    eventId, session.getArtistName(), session.getStatus());
                return;
            }

        // 2. WaitingRoom → 첫 아티스트 큐로 팬 한 명 공급
        String fedFan = feedFirstArtistIfNeeded(eventId, session.getArtistUuid(), BREAK_TIME_SEC);

        if(fedFan == null) {
            log.info("행사 시작 시 WaitingRoom에 팬이 없음: eventId={}", eventId);
        } else {
            log.info("행사 시작: 첫 팬 {} 을 {} : {} 큐로 이동 완료", fedFan, session.getArtistName(), session.getArtistUuid());
        }
    }

    private String feedFirstArtistIfNeeded(Long eventId, String firstArtistUuid, int breakSec) {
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
        if (size != null && size == 1) {       // 0 → 1 로 변했을 때만
            VideoSessionDto session = videoSessionService
                    .getVideoSession(eventId, firstArtistUuid)
                    .orElseThrow(() -> new IllegalStateException("세션이 존재하지 않음"));

            videoSessionScheduler.startIfIdle(
                    eventId,
                    firstArtistUuid,
                    session.getRoomId(),
                    breakSec);
        }

        log.info("WaitingRoom → ArtistQueue 이동 완료: fanUuid={}, artist={}, queueSize={}",
                firstFanUuid, firstArtistUuid, size);
        return firstFanUuid;
    }
}
