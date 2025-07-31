package com.muse_eum.app.common.redis.service;

import com.muse_eum.app.common.redis.dto.FanStatusDto;

import java.util.Map;

public interface FanStatusService {
    void updateFanStatus(String fanUuid, FanStatusDto fanStatusDto);

    Map<Object, Object> getFanStatus(String fanUuid);

    void updateFanOnlyStatus(String fanUuid, String newStatus);

    Boolean deleteFanStatus(String fanUuid);


}
