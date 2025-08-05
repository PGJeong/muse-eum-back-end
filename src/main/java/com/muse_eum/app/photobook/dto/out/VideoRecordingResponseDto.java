package com.muse_eum.app.photobook.dto.out;

import com.muse_eum.app.common.domain.VideoRecording;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class VideoRecordingResponseDto {
    private Long videoRecordingId;
    private String fileUrl;
    private Double duration;

    public static VideoRecordingResponseDto toDto(VideoRecording videoRecording) {
        return VideoRecordingResponseDto.builder()
                .videoRecordingId(videoRecording.getId())
                .fileUrl(videoRecording.getFileUrl())
                .duration(videoRecording.getDuration())
                .build();
    }
}
