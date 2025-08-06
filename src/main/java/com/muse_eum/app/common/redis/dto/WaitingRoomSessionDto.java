package com.muse_eum.app.common.redis.dto;

import com.muse_eum.app.common.redis.RedisKeyGenerator;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.cglib.core.Local;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@Builder
public class WaitingRoomSessionDto {
    private String waitingRoomId;
    private Long eventId;
    private String managerUuid;
    private String status;
    private LocalDateTime createdAt;
    private Long activeAt;
    private String waitingRoomQueueKey;

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("waitingRoomId", waitingRoomId);
        map.put("eventId", eventId);
        map.put("managerUuid", managerUuid);
        map.put("status", status);
        map.put("createdAt", createdAt != null ? createdAt.toString() : null);
        map.put("activeAt", activeAt);
        map.put("waitingRoomQueueKey", waitingRoomQueueKey);
        return map;
    }

    public static WaitingRoomSessionDto active(Long eventId, String managerUuid, String waitingRoomId) {
        String waitingQueueKey = RedisKeyGenerator.generateWaitingRoomQueueKey(eventId);
        return WaitingRoomSessionDto.builder()
                .waitingRoomId(waitingRoomId)
                .eventId(eventId)
                .managerUuid(managerUuid)
                .status("ACTIVE")
                .createdAt(LocalDateTime.now())
                .waitingRoomQueueKey(waitingQueueKey)
                .build();
    }

}
