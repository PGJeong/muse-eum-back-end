package com.muse_eum.app.room.service;

import com.muse_eum.app.room.dto.SessionResponseDto;


public interface RoomService {
    public SessionResponseDto createEventSession(Long eventId, String managerUuid);
    public String createArtistConnectionToken(Long eventId, String artistUuid);
    public String createFanConnectionToken (Long eventId, String artistUuid, String fanUuid);
    public String createFanConnectionTokenInWaitingroom(Long eventId);

}
