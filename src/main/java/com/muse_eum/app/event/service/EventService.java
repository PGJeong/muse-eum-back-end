package com.muse_eum.app.event.service;

import com.muse_eum.app.room.dto.response.WaitingRoomResponseDto;

public interface EventService {
    public WaitingRoomResponseDto createWaitingRoom(Long eventId, String managerUuid);
}
