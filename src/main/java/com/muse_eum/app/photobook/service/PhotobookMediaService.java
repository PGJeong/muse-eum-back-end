package com.muse_eum.app.photobook.service;

import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.photobook.dto.in.LivePhotoRequestDto;
import com.muse_eum.app.photobook.dto.in.RecordingRequestDto;
import com.muse_eum.app.photobook.dto.in.SmileDetectionSelectRequestDto;
import com.muse_eum.app.photobook.dto.out.LivePhotoResponseDto;
import com.muse_eum.app.photobook.dto.out.SmileDetectionFinalResponseDto;
import com.muse_eum.app.photobook.dto.out.SmilePhotoResponseDto;
import com.muse_eum.app.photobook.dto.out.VideoRecordingResponseDto;
import java.util.List;

public interface PhotobookMediaService {
    void createLiveImages(LivePhotoRequestDto requestDto, String uuid);

    void createSmileImage(SmileDetectionSelectRequestDto requestDto, String uuid);

    void createRecordingVideo(String uuid, Long photobookId, RecordingRequestDto requestDto);

    List<LivePhotoResponseDto> getLivePhotoList(String uuid, Long photobookId, String artistUuid);

    void deleteLivePhoto(Long photobookId, Long livePhotoId, String uuid);

    boolean getSmileDetectionSelected(Long photobookId, String uuid);

    boolean updateSmileDetectionSelected(Long photobookId, String uuid);

    SmilePhotoResponseDto getSmileDetectionByEight(Long photobookId, String uuid, String artistUuid);

    void createSmileDetectionFinal(String uuid, SmileDetectionSelectRequestDto requestDto);

    List<SmileDetectionFinalResponseDto> getSmileDetectionFinal(Long photobookId, String artist, String uuid);

    List<VideoRecordingResponseDto> getVideoRecording(
            Long photobookId, String uuid, String artist);

    void createRecordingVideoFromServer(String fanUuid, Long eventId, String artistUuid, String videoUrl, Double duration, Long size);
}
