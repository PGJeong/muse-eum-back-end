package com.muse_eum.app.event.controller;

import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.common.utils.CursorPage;
import com.muse_eum.app.event.dto.out.EventInfoResponseDto;
import com.muse_eum.app.event.dto.out.EventResponseDto;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestParam;

public interface EventController {
    BaseResponse<CursorPage<EventResponseDto>> getAllEvents(
            String keyword,
            String sortBy,
            Long lastId,
            Integer pageSize,
            Integer pageNo
    );

    BaseResponse<EventInfoResponseDto> getEventById(Long eventId);

    BaseResponse<CursorPage<EventResponseDto>> getMyEvents(
            String keyword,
            CustomUserDetails user,
            String sortBy,
            Long lastId,
            Integer pageSize,
            Integer pageNo
    );
}