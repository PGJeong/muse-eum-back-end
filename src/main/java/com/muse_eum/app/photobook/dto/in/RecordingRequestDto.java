package com.muse_eum.app.photobook.dto.in;

import com.muse_eum.app.common.domain.Photobook;
import com.muse_eum.app.common.domain.VideoRecording;
import lombok.Builder;
import lombok.Getter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Builder
public class RecordingRequestDto {
    private String artistUuid;
    private MultipartFile video;
    public VideoRecording toEntity(
            String videoUrl,
            Double duration,
            Long size,
            Photobook photobook) {
        return VideoRecording.builder()
                .photobookId(photobook.getId())
                .fanUuid(photobook.getFanUuid())
                .artistUuid(artistUuid)
                .eventId(photobook.getEventId())
                .fileUrl(videoUrl)
                .duration(duration)
                .size(size)
                .build();
    }
}
