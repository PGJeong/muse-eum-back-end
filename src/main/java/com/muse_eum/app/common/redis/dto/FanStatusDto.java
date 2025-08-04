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
    private LocalDateTime sessionStartTime;
    private String nextArtistUuid;
    private String nextArtistName;
    private int remainingFans;

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("current_status", currentStatus);
        map.put("current_meeting_session", currentMeetingSession);
        map.put("current_artist_uuid", currentArtistUuid);
        map.put("current_artist_name", currentArtistName);
        map.put("session_start_time", sessionStartTime != null ? sessionStartTime.toString() : null);
        map.put("next_artist_uuid", nextArtistUuid);
        map.put("next_artist_name", nextArtistName);
        map.put("remaining_fans", remainingFans);
        return map;
    }

    public static FanStatusDto setFanStatusEnteredWaitingRoom() {
        return FanStatusDto.builder()
                .currentStatus(FanStatus.WAITING_ROOM)
                .build();

    }
}

enum FanStatus {
    WAITING_ROOM, IN_SESSION, MOVED_TO_NEXT_QUEUE, COMPLETED, DISCONNECTED, REJOINING
}
