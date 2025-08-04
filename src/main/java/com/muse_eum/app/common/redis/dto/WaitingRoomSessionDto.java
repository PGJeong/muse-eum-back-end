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
        map.put("waiting_room_id", waitingRoomId);
        map.put("event_id", eventId);
        map.put("status", status);
        map.put("created_at", createdAt != null ? createdAt.toString() : null);
        map.put("active_at", activeAt != null ? activeAt.toString() : null);
        map.put("waiting_room_queue_key", waitingRoomQueueKey);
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
