package com.muse_eum.app.common.redis.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.*;

@Getter
@Setter
@Builder
public class FanStatusDto {
    private FanStatus currentStatus; // WAITING_ROOM, IN_SESSION, MOVED_TO_NEXT_QUEUE, COMPLETED, DISCONNECTED, REJOINING
    private String currentMeetingSession;
    private String currentArtistUuid;
    private String currentArtistName;
    private String connectionId;
    private String connectionToken; 
    private String nextArtistUuid;
    private String nextArtistName;
    private int remainingFans;
    private int order;

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("currentStatus", currentStatus);
        map.put("currentMeetingSession", currentMeetingSession);
        map.put("currentArtistUuid", currentArtistUuid);
        map.put("currentArtistName", currentArtistName);
        map.put("connectionId", connectionId);
        map.put("connectionToken", connectionToken);
        map.put("nextArtistUuid", nextArtistUuid);
        map.put("nextArtistName", nextArtistName);
        map.put("remainingFans", remainingFans);
        map.put("order", order);
        return map;
    }

    public static FanStatusDto setFanStatusEnteredWaitingRoom(String firstArtistUuid, String firstArtistName, int order, String connectionId) {
        return FanStatusDto.builder()
                .order(order)
                .nextArtistUuid(firstArtistUuid)
                .nextArtistName(firstArtistName)
                .currentStatus(FanStatus.WAITING_ROOM)
                .connectionId(connectionId)
                .build();

    }
}

enum FanStatus {
    WAITING_ROOM, IN_SESSION, MOVED_TO_NEXT_QUEUE, COMPLETED, DISCONNECTED, REJOINING
}
