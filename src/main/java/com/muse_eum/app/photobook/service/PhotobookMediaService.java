package com.muse_eum.app.photobook.service;

import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.photobook.dto.in.LivePhotoRequestDto;
import com.muse_eum.app.photobook.dto.in.RecordingRequestDto;
import com.muse_eum.app.photobook.dto.in.SmilePhotoRequestDto;
import com.muse_eum.app.photobook.dto.in.SmileSelectionReqeustDto;
import com.muse_eum.app.photobook.dto.out.LivePhotoResponseDto;
import com.muse_eum.app.photobook.dto.out.SmilePhotoFinalResponseDto;
import com.muse_eum.app.photobook.dto.out.SmilePhotoResponseDto;
import com.muse_eum.app.photobook.dto.out.SmilePhotoSelectedResponseDto;
import com.muse_eum.app.photobook.dto.out.VideoRecordingResponseDto;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;

public interface PhotobookMediaService {
    void createLiveImages(LivePhotoRequestDto requestDto, String uuid);

    void createSmileImage(SmilePhotoRequestDto requestDto, String uuid);

    void createRecordingVideo(String uuid, Long photobookId, RecordingRequestDto requestDto);

    List<LivePhotoResponseDto> getLivePhotoList(String uuid, Long photobookId, String artistUuid);

    void deleteLivePhoto(Long photobookId, Long livePhotoId, String uuid);

    void deleteSmilePhoto(Long photobookId, Long smilePhotoId, String uuid);

    List<SmilePhotoSelectedResponseDto> getSmilePhotoSelected(Long photobookId, String uuid);

    SmilePhotoResponseDto getSmileCandidates(Long photobookId, String uuid, String artistUuid);

    void createSmilePhotoFinal(String uuid, SmilePhotoRequestDto requestDto);

    List<SmilePhotoFinalResponseDto> getFinalSmilePhoto(Long photobookId, String artist, String uuid);

    List<VideoRecordingResponseDto> getVideoRecording(
            Long photobookId, String uuid, String artist);
}
