package com.muse_eum.app.room.service;

import com.muse_eum.app.common.openvidu.dto.ConnectionObjectDto;
import com.muse_eum.app.room.dto.SessionResponseDto;
import com.muse_eum.app.room.dto.response.WaitingRoomResponseDto;


public interface RoomService {
    public SessionResponseDto createEventSession(Long eventId, String managerUuid);
    public WaitingRoomResponseDto createWaitingRoom(Long eventId, String managerUuid);
    public ConnectionObjectDto createArtistConnectionToken(Long eventId, String artistUuid);
    public ConnectionObjectDto createFanConnectionToken(Long eventId, String artistUuid, String fanUuid);
    public ConnectionObjectDto createFanConnectionTokenInWaitingroom(Long eventId, String fanUuid);
    public void CloseEventSession(Long eventId, String managerUuid);
    public void CloseWaitingRoomSession(Long eventId, String managerUuid);
    public void startEnterArtistSessions(Long eventId, String managerUuid);
    String feedFirstArtistIfNeeded(Long eventId, String firstArtistUuid, int breakSec);
}
