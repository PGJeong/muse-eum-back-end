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
//    private String fanUuid;
    private SessionStatus status;
    private String connectionId;
    private Long createdAt;
    private Long activeAt;
    private Boolean recording;

    // Map으로 변환
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("room_id", roomId);
        map.put("event_id", eventId);
        map.put("artist_uuid", artistUuid);
//        map.put("fan_uuid", fanUuid);
        map.put("status", status);
        map.put("connectionId", connectionId);
        map.put("created_at", createdAt != null ? createdAt.toString() : null);
        map.put("active_at", activeAt != null ? activeAt.toString() : null);
        map.put("recording", recording);
        return map;
    }
}
