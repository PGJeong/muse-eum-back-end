package com.muse_eum.app.common.WebClient.openvidu.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OpenViduWebhookDto {
    private String event;          // participantJoined, participantLeft …
    private long  timestamp;       // ms
    private SessionInfo session;   // 내부 객체
    private ConnectionInfo connection;

    @Getter @Setter
    public static class SessionInfo {
        private String sessionId;        // 실제 roomId
        private String customSessionId;  // 우리가 만든 "eventId:artistUuid" 형태
    }

    @Getter @Setter
    public static class ConnectionInfo {
        private String connectionId;
        private String role;             // PUBLISHER / SUBSCRIBER
        private String serverData;       // fanUuid·artistUuid 등
    }
}
