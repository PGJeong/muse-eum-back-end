package com.muse_eum.app.common.openvidu.dto;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
@Getter
@Setter
@ToString
public class RecordingResponseDto {
    private String id;
    private String object;
    private String name;
    private String outputMode;
    private boolean hasAudio;
    private boolean hasVideo;
    private String resolution;
    private Integer frameRate;
    private String recordingLayout;
    private String customLayout;
    private String sessionId;
    private long createdAt;
    private long size;
    private double duration;
    private String url;
    private String status;
}
