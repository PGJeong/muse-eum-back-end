package com.muse_eum.app.room.service;

import com.muse_eum.app.room.dto.SessionResponseDto;


public interface RoomService {
    public SessionResponseDto createEventSession(Long eventId, String managerUuId);
    public String createArtistConnectionToken(Long eventId, String artistUuId);
}
