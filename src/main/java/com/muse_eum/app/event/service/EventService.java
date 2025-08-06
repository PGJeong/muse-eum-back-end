package com.muse_eum.app.event.service;

import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.common.utils.CursorPage;
import com.muse_eum.app.event.dto.in.ArtistEventRequestDto;
import com.muse_eum.app.event.dto.in.EventRequestDto;
import com.muse_eum.app.event.dto.out.ArtistEventResponseDto;
import com.muse_eum.app.event.dto.out.EventInfoResponseDto;
import com.muse_eum.app.event.dto.out.EventResponseDto;
import com.muse_eum.app.room.dto.response.WaitingRoomResponseDto;
import org.springframework.web.bind.annotation.PathVariable;

public interface EventService {
    CursorPage<EventResponseDto> getAllEvents(
            String keyword,
            String sortBy,
            Long lastId,
            Integer pageSize,
            Integer pageNo
    );

    EventInfoResponseDto getEventById(Long eventId);

    CursorPage<EventResponseDto> getMyEvents(
            String keyword,
            String uuid,
            String sortBy,
            Long lastId,
            Integer pageSize,
            Integer pageNo
    );

    void createEvent(String uuid, EventRequestDto requestDto);

    String getEventNoticeById(Long eventId);

    void createEventArtists(Long eventId, ArtistEventRequestDto requestDto);

    ArtistEventResponseDto getEventArtists(Long eventId, String uuid);
}
