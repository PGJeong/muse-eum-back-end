package com.muse_eum.app.event.service;

import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.common.utils.CursorPage;
import com.muse_eum.app.event.dto.in.ArtistEventRequestDto;
import com.muse_eum.app.event.dto.in.EventRequestDto;
import com.muse_eum.app.event.dto.in.EventUpdateRequestDto;
import com.muse_eum.app.event.dto.out.ArtistEventResponseDto;
import com.muse_eum.app.event.dto.out.EventInfoResponseDto;
import com.muse_eum.app.event.dto.out.EventResponseDto;
import com.muse_eum.app.event.dto.out.FanEventResponseDto;
import com.muse_eum.app.room.dto.response.WaitingRoomResponseDto;
import com.muse_eum.app.script.dto.out.GroupImageResponseDto;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.multipart.MultipartFile;

public interface EventService {
    CursorPage<EventResponseDto> getAllEvents(
            String keyword,
            String sortBy,
            String status,
            Long lastId,
            Integer pageSize,
            Integer pageNo
    );

    EventInfoResponseDto getEventById(Long eventId);

    CursorPage<EventResponseDto> getMyEvents(
            String keyword,
            String uuid,
            String sortBy,
            String status,
            Long lastId,
            Integer pageSize,
            Integer pageNo
    );

    void createEvent(String uuid, EventRequestDto requestDto);

    String getEventNoticeById(Long eventId);

    void createEventArtists(Long eventId, List<ArtistEventRequestDto> requestDto);

    List<ArtistEventResponseDto> getEventArtists(Long eventId, String uuid);

    void updateEvent(String uuid, Long eventId, EventUpdateRequestDto requestDto);

    void updateEventImage(String uuid, Long eventId, MultipartFile image);

    List<FanEventResponseDto> getEventFans(Long eventId);

    String getGroupImage(Long eventId);

}
