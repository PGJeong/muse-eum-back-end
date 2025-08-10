package com.muse_eum.app.event.repository;

import com.muse_eum.app.common.utils.CursorPage;
import com.muse_eum.app.event.dto.out.ArtistEventResponseDto;
import com.muse_eum.app.event.dto.out.EventResponseDto;
import com.muse_eum.app.event.dto.out.FanEventResponseDto;
import java.util.List;

public interface EventRepositoryCustom {

    CursorPage<EventResponseDto> getEventByPage(
            String keyword,
            String sortBy,
            String status,
            Long lastId,
            Integer pageSize,
            Integer pageNo
    );

    CursorPage<EventResponseDto> getMyEventByPage(
            String role,
            String uuid,
            String keyword,
            String sortBy,
            String status,
            Long lastId,
            Integer pageSize,
            Integer pageNo
    );

    List<ArtistEventResponseDto> getEventArtists(Long eventId);

    List<FanEventResponseDto> getFanEventList(Long eventId);
}
