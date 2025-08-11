package com.muse_eum.app.common.openvidu.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true) // 알 수 없는 필드 무시
public class OpenViduWebhookDto {
    private String event; // participantJoin 등
    private long timestamp;

    // participantJoined 이벤트용 필드들
    private String sessionId;     // customSessionId가 여기 들어옴
    private String connectionId;
    private String serverData;

    // webrtcConnectionCreated 이벤트용
    private String connection;    // "INBOUND"/"OUTBOUND" 문자열

    public SessionInfo getSession() {
        SessionInfo session = new SessionInfo();
        session.setCustomSessionId(this.sessionId);
        return session;
    }

    public ConnectionInfo getConnection() {
        ConnectionInfo conn = new ConnectionInfo();
        conn.setConnectionId(this.connectionId);
        conn.setServerData(this.serverData);
        return conn;
    }

    @Getter @Setter
    public static class SessionInfo {
        private String sessionId;        // 실제 OpenVidu sessionId
        private String customSessionId;  // 우리가 만든 "eventId:artistUuid" 형태
    }

    @Getter @Setter
    public static class ConnectionInfo {
        private String connectionId;     // 서비스에서 사용
        private String role;             // PUBLISHER / SUBSCRIBER
        private String serverData;       // 서비스에서 JSON 파싱해서 사용
        private String direction;        // INBOUND/OUTBOUND용 (새로 추가)

        // 기본 생성자
        public ConnectionInfo() {}

        // 문자열에서 생성하는 생성자 (INBOUND/OUTBOUND 처리용)
        @JsonCreator
        public ConnectionInfo(String direction) {
            this.direction = direction;
        }
    }

    @Override
    public String toString() {
        return "OpenViduWebhookDto => \n event:  " + event
                + " \ntimestamp: " + timestamp
                + " \nsessionId: " + sessionId
                + " \nconnectionId: " + connectionId
                + " \nserverData: " + serverData
                + " \nconnection: " + connection;
    }
}
