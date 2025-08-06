package com.muse_eum.app.common.redis.dto;

import com.muse_eum.app.common.enums.SessionStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.*;

@Getter
@Setter
@Builder
@ToString
public class VideoSessionDto {
    private String roomId;
    private Long eventId;
    private String artistUuid;
    private String fanUuid;
    private SessionStatus status;
    private String connectionId;
    private Long createdAt;
    private Long activeAt;
    private Boolean recording;

    // Map으로 변환
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("roomId", roomId);
        map.put("eventId", eventId);
        map.put("artistUuid", artistUuid);
        map.put("status", status);
        map.put("connectionId", connectionId);
        map.put("createdAt", createdAt);
        map.put("activeAt", activeAt);
        map.put("recording", recording);
        map.put("fanUuid", fanUuid);
        return map;
    }
}
