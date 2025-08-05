package com.muse_eum.app.common.redis.dto;

import com.muse_eum.app.common.enums.SessionStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.*;

@Getter
@Setter
public class ChatSessionDto {
    private String hostId; // 아티스트, 매니저 UUID
    private String fanId;  // 팬 UUID
    private LocalDateTime joinedAt; // 채팅방 생성 시간
    private SessionStatus status; // 채팅방 상태: "ACTIVE" / "END"
    private LocalDateTime lastJoined; // 마지막 채팅방 입장 시간

    // Map으로 변환
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("hostId", hostId);
        map.put("fanId", fanId);
        map.put("joinedAt", joinedAt);
        map.put("status", status);
        map.put("lastJoined", lastJoined);
        return map;
    }
}

