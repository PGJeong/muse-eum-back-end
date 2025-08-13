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
    private String artistName;
    private String currentFanUuid;
    private SessionStatus status;
    private String artistConnectionId;
    private String createdAt;
    private Long activeAt;
    private Integer remainingFanCnt;
    private String recordingId;

    // Map으로 변환
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("roomId", roomId);
        map.put("eventId", eventId);
        map.put("artistUuid", artistUuid);
        map.put("artistName", artistName);
        map.put("status", status);
        map.put("artistConnectionId", artistConnectionId);
        map.put("createdAt", createdAt);
        map.put("activeAt", activeAt);
        map.put("remainingFanCnt", remainingFanCnt);
        map.put("currentFanUuid", currentFanUuid);
        map.put("recordingId", recordingId);
        return map;
    }
}
