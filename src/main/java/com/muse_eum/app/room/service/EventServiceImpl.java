package com.muse_eum.app.room.service;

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
import com.muse_eum.app.room.dto.EventSessionDto;
import com.muse_eum.app.room.dto.EventSessionResponseDto;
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
public class EventServiceImpl implements EventService {
    private final EventRepository eventRepository;
    private final EventArtistRepository eventArtistRepository;
    private final VideoSessionService videoSessionService;
    private final OpenViduService openViduService;

    @Override
    @Transactional
    public EventSessionResponseDto createEventSession(Long eventId, String managerUuId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_EVENT));

        if (!event.getManagerUuid().equals(managerUuId)) {
            throw new BaseException(BaseResponseStatus.FORBIDDEN_EVENT);
        }
        // 행사 참여 아티스트 목록 조회
        List<EventArtist> artists = eventArtistRepository.findByEventIdOrderByArtistOrderAsc(eventId);
        List<EventSessionDto> rooms = new ArrayList<>();

        // 각 아티스트에 대한 세션 생성 및 Redis 저장
        try {
            for (EventArtist artist : artists) {
                EventSessionDto sessionInfo = createAndStoreSession(eventId, artist);
                rooms.add(sessionInfo);
            }
        } catch (OpenViduJavaClientException | OpenViduHttpException e) {
            log.error("OpenVidu Exception while initialize session: {}", e.getMessage());
            throw new BaseException(BaseResponseStatus.OPENVIDU_API_ERROR);
        }
        return new EventSessionResponseDto(event, rooms);
    }

    private EventSessionDto createAndStoreSession(Long eventId, EventArtist artist)
            throws OpenViduJavaClientException, OpenViduHttpException {
        // 세션 ID 생성
        String key = RedisKeyGenerator.generateVideoSessionKey(eventId, artist.getArtistUuid());

        // OpenVidu 세션 생성
        openViduService.initializeSession(Map.of("customSessionId", key));

        // Redis에 세션 저장
        VideoSessionDto sessionDto = VideoSessionDto.builder()
                .createdAt(LocalDateTime.now())
                .roomId(key)
                .eventId(eventId)
                .artistUuid(artist.getArtistUuid())
                .status(SessionStatus.WAITING)
                .build();
        videoSessionService.createVideoSession(eventId, artist.getArtistUuid(), sessionDto);

        // 리턴할 dto 값 생성
        return EventSessionDto.builder()
                .roomId(key)
                .artistUuid(artist.getArtistUuid())
                .order(artist.getArtistOrder())
                .build();
    }
}
