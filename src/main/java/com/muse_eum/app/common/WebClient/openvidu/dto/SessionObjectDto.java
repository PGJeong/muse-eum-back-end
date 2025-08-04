package com.muse_eum.app.common.WebClient.openvidu.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class SessionObjectDto {
    private String id;                 // "ses_YnDaGYNcd7"
    private String object;             // "session"
    private Long createdAt;            // 1538481996019
    private String mediaMode;          // ROUTED | RELAYED
    private String recordingMode;      // MANUAL | ALWAYS

    /** 기본 녹화 설정 */
    @JsonProperty("defaultRecordingProperties")
    private RecordingProperties defaultRecordingProperties;

    /** 세션 생성 시 지정한 커스텀 ID (없으면 null) */
    private String customSessionId;

    /** 현재 연결 정보 */
    private Connections connections;

    private Boolean recording;         // true ↔ false
    private Boolean broadcasting;      // true ↔ false
    private String forcedVideoCodec;   // VP8 | VP9 | H264 | …
    private Boolean allowTranscoding;
    private String mediaNodeId;        // OpenVidu PRO 클러스터용

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class RecordingProperties {
        private String name;
        private Boolean hasAudio;
        private Boolean hasVideo;
        private String outputMode;         // COMPOSED, INDIVIDUAL…
        private String recordingLayout;    // BEST_FIT, CUSTOM, …
        private String resolution;         // “1280x720”
        private Integer frameRate;         // 25
        private Long shmSize;              // 536 870 912
        private String mediaNode;          // media_i-xxxxxx (PRO)
    }

    @Getter @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Connections {
        private Integer numberOfElements;          // 0, 1, 2…
        private List<Connection> content;          // 참가자 배열
    }

    /** Connection 객체는 필요 필드만  */
    @Getter @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Connection {
        private String connectionId;
        private String status;              // active | pending | …
        private String role;                // PUBLISHER | SUBSCRIBER
        private Long createdAt;             // 연결이 생성된 시간 (UTC 밀리초)
        private Long activeAt;              // Session.connect() 호출로 토큰이 사용된 시각 (UTC 밀리초)
    }
}



