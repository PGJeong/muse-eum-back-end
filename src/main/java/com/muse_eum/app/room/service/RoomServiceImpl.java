package com.muse_eum.app.room.service;

import com.muse_eum.app.common.WebClient.openvidu.OpenViduClient;
import com.muse_eum.app.common.WebClient.openvidu.dto.SessionObjectDto;
import com.muse_eum.app.common.domain.Event;
import com.muse_eum.app.common.domain.EventArtist;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.enums.SessionStatus;
import com.muse_eum.app.common.exception.BaseException;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.common.redis.dto.VideoSessionDto;
import com.muse_eum.app.common.redis.service.VideoSessionService;
import com.muse_eum.app.common.repository.EventArtistRepository;
import com.muse_eum.app.common.repository.EventRepository;
import com.muse_eum.app.room.dto.SessionDto;
import com.muse_eum.app.room.dto.SessionResponseDto;
import io.openvidu.java.client.OpenViduHttpException;
import io.openvidu.java.client.OpenViduJavaClientException;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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

    @Override
    @Transactional
    public SessionResponseDto createEventSession(Long eventId, String managerUuId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_EVENT));

        if (!event.getManagerUuid().equals(managerUuId)) {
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
