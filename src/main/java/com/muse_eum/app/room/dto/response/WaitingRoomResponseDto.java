package com.muse_eum.app.room.dto.response;

import com.muse_eum.app.common.WebClient.openvidu.dto.ConnectionObjectDto;
import com.muse_eum.app.common.redis.dto.WaitingRoomSessionDto;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class WaitingRoomResponseDto {
    private ConnectionObjectDto connection;
    private WaitingRoomSessionDto waitingRoomInfo;
}
