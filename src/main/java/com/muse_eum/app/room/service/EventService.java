package com.muse_eum.app.room.service;

import com.muse_eum.app.room.dto.EventSessionResponseDto;


public interface EventService {
    public EventSessionResponseDto createEventSession(Long eventId, String managerUuId);
}
