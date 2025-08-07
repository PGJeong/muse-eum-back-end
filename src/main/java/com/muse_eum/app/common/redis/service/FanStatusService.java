package com.muse_eum.app.common.redis.service;

import com.muse_eum.app.common.redis.dto.FanStatusDto;

import java.util.Map;
import java.util.Optional;

public interface FanStatusService {
    void updateFanStatus(String fanUuid, FanStatusDto fanStatusDto);

    Optional<FanStatusDto> getFanStatus(String fanUuid);

    void updateFanOnlyStatus(String fanUuid, String newStatus);
    void updateFanOnlyConnectionId(String fanUuid, String connectionId);
    void updateFanEnteredSession(String fanUuid, String currentArtistUuid, String currentArtistName, String nextArtistUuid, String nextArtistName);

    Boolean deleteFanStatus(String fanUuid);




}
