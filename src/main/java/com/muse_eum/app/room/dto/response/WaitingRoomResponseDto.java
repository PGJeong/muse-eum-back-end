package com.muse_eum.app.room.dto.response;

import com.muse_eum.app.common.openvidu.dto.ConnectionObjectDto;
import com.muse_eum.app.common.redis.dto.WaitingRoomSessionDto;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class WaitingRoomResponseDto {
    private ConnectionObjectDto connection;
    private WaitingRoomSessionDto waitingRoomInfo;
}
