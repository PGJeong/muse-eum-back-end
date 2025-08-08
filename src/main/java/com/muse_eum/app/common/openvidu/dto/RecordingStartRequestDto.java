package com.muse_eum.app.common.openvidu.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecordingStartRequestDto {
    private String session;
    private String name;
    private String outputMode;
    private Boolean hasAudio;
    private Boolean hasVideo;
    private String recordingLayout;
}
