package com.muse_eum.app.room.service;

import com.muse_eum.app.common.WebClient.openvidu.OpenViduClient;
import com.muse_eum.app.common.WebClient.openvidu.dto.ConnectionObjectDto;
import com.muse_eum.app.common.WebClient.openvidu.dto.SessionObjectDto;
import com.muse_eum.app.common.domain.Event;
import com.muse_eum.app.common.domain.EventArtist;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.enums.SessionStatus;
import com.muse_eum.app.common.exception.BaseException;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.common.redis.dto.FanStatusDto;
import com.muse_eum.app.common.redis.dto.VideoSessionDto;
import com.muse_eum.app.common.redis.dto.WaitingRoomSessionDto;
import com.muse_eum.app.common.redis.service.VideoSessionService;
import com.muse_eum.app.common.redis.service.WaitingRoomSessionService;
import com.muse_eum.app.common.repository.EventArtistRepository;
import com.muse_eum.app.common.repository.EventRepository;
import com.muse_eum.app.room.dto.SessionDto;
import com.muse_eum.app.room.dto.SessionResponseDto;
import jakarta.transaction.Transactional;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomServiceImpl implements RoomService {
    private final EventRepository eventRepository;
    private final EventArtistRepository eventArtistRepository;
    private final VideoSessionService videoSessionService;
    private final OpenViduClient openViduClient;
    private final WaitingRoomSessionService waitingRoomSessionService;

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
        List<SessionDto> rooms = new ArrayList<>();

        // 각 아티스트에 대한 세션 생성 및 Redis 저장
            for (EventArtist artist : artists) {
                rooms.add(createAndStoreSession(eventId, artist));
            }
        return new SessionResponseDto(event, rooms);
    }

    @Override
    public String createArtistConnectionToken(Long eventId, String artistUuid) {
        VideoSessionDto sessionDto = videoSessionService
                .getVideoSession(eventId, artistUuid)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_SESSION));

        ConnectionObjectDto connection = openViduClient.createConnection(sessionDto.getRoomId(),ROLE_PUBLISHER, artistUuid);
        String token = connection.getToken();

        // Redis 상태 업데이트
        // 세션 상태 변경과 아티스트 입장 후 활성화 시간은 webhook으로 실제 세션에 입장했을 때 변경한다.
//        sessionDto.setStatus(SessionStatus.ACTIVE);
        sessionDto.setConnectionId(connection.getConnectionId());  // 필요 시 저장
        sessionDto.setCreatedAt(connection.getCreateAt());
        videoSessionService.updateVideoSession(eventId, artistUuid, sessionDto);

        log.info("Artist {} joined session {} (event {})", artistUuid, sessionDto.getRoomId(), eventId);
        return token;
    }

    @Override
    public String createFanConnectionToken(Long eventId, String artistUuid,String fanUuid) {
        VideoSessionDto sessionDto = videoSessionService
                .getVideoSession(eventId, artistUuid)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_SESSION));

        // connection token 요청
        ConnectionObjectDto connection = openViduClient.createConnection(sessionDto.getRoomId(),ROLE_PUBLISHER, artistUuid);
        String token = connection.getToken();

        // redis 상태 업데이트
        FanStatusDto fanStatus = FanStatusDto.builder()
                .currentMeetingSession(sessionDto.getRoomId())
                .currentArtistUuid(artistUuid)
                .build();

        // 세션 상태와 입장 후 활성화 시간은 웹훅으로 실제 세션에 입장했을 때 변경
        



        return token;
    }

    @Override
    public String createFanConnectionTokenInWaitingroom(Long eventId, String fanUuid) {
        WaitingRoomSessionDto waitingRoom = waitingRoomSessionService.getWaitingRoomSession(eventId)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_SESSION));
        // connection 연결 요청 후 토큰 받아오기
        // 토큰 받아온 후 팬 상태 변경
        // 팬 대기실 zset에 추가
        // 로큰 리턴
        openViduClient.createConnection(waitingRoom.getWaitingRoomId(), ROLE_SUBSCRIBER, fanUuid);
        return "";
    }

    private SessionDto createAndStoreSession(Long eventId, EventArtist artist) {
        // 세션 ID 생성
        String sessionId = RedisKeyGenerator.generateVideoSessionKey(eventId, artist.getArtistUuid());

        // OpenVidu 세션 생성
        SessionObjectDto newSession = openViduClient.createSession(sessionId);

        // Redis에 세션 저장
        VideoSessionDto sessionDto = VideoSessionDto.builder()
                .roomId(sessionId)
                .eventId(eventId)
                .artistUuid(artist.getArtistUuid())
                .status(SessionStatus.WAITING)
                .createdAt(newSession.getCreatedAt())
                .recording(newSession.getRecording())
                .build();
        videoSessionService.createVideoSession(eventId, artist.getArtistUuid(), sessionDto);

        // 리턴할 dto 값 생성
        return SessionDto.builder()
                .roomId(sessionId)
                .artistUuid(artist.getArtistUuid())
                .order(artist.getArtistOrder())
                .build();
    }
}
