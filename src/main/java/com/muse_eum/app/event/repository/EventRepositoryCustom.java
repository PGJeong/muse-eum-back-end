package com.muse_eum.app.event.repository;

import com.muse_eum.app.common.utils.CursorPage;
import com.muse_eum.app.event.dto.out.EventResponseDto;

public interface EventRepositoryCustom {

    CursorPage<EventResponseDto> getEventByPage(
            String keyword,
            String sortBy,
            Long lastId,
            Integer pageSize,
            Integer pageNo
    );

    CursorPage<EventResponseDto> getEventByPage(
            String uuid,
            String keyword,
            String sortBy,
            Long lastId,
            Integer pageSize,
            Integer pageNo
    );
}
