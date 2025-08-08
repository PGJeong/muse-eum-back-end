package com.muse_eum.app.event.controller;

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
import com.muse_eum.app.script.dto.out.GroupImageResponseDto;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

public interface EventController {
    BaseResponse<CursorPage<EventResponseDto>> getAllEvents(
            String keyword,
            String sortBy,
            String status,
            Long lastId,
            Integer pageSize,
            Integer pageNo
    );

    BaseResponse<EventInfoResponseDto> getEventById(Long eventId);

    BaseResponse<CursorPage<EventResponseDto>> getMyEvents(
            String keyword,
            CustomUserDetails user,
            String sortBy,
            String status,
            Long lastId,
            Integer pageSize,
            Integer pageNo
    );

    BaseResponse<Void> createEvent(CustomUserDetails user, EventRequestDto requestDto);

    BaseResponse<String> getEventNoticeById(Long eventId);

    BaseResponse<Void> createEventArtists(Long eventId, CustomUserDetails user, List<ArtistEventRequestDto> requestDto);

    BaseResponse<List<ArtistEventResponseDto>> getEventArtists(Long eventId, CustomUserDetails user);

    BaseResponse<Void> updateEvent(
            CustomUserDetails user, Long eventId, EventUpdateRequestDto requestDto);

    BaseResponse<Void> updateEventImage(
            CustomUserDetails user, Long eventId, MultipartFile image);

    BaseResponse<List<FanEventResponseDto>> getEventFans(Long eventId, CustomUserDetails user);

    BaseResponse<String> getGroupImage(Long eventId, CustomUserDetails user);
}