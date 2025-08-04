package com.muse_eum.app.common.redis.service;

import com.muse_eum.app.common.redis.dto.WaitingRoomSessionDto;

import java.util.Optional;

public interface WaitingRoomSessionService {

    void createWaitingRoomSession(Long eventId, WaitingRoomSessionDto waitingRoomSessionDto);

    void updateWaitingRoomSession(Long eventId, WaitingRoomSessionDto waitingRoomSessionDto);

    Optional<WaitingRoomSessionDto> getWaitingRoomSession(Long eventId);



    void updateWaitingRoomSessionStatus(Long eventId, String newStatus);

    Boolean deleteWaitingRoomSession(Long eventId);
}
