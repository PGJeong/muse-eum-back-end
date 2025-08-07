package com.muse_eum.app.photobook.controller;

import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.photobook.dto.in.LivePhotoRequestDto;
import com.muse_eum.app.photobook.dto.in.RecordingRequestDto;
import com.muse_eum.app.photobook.dto.in.SmilePhotoRequestDto;
import com.muse_eum.app.photobook.dto.out.SmilePhotoFinalResponseDto;
import com.muse_eum.app.photobook.dto.out.SmilePhotoResponseDto;
import com.muse_eum.app.photobook.dto.out.SmilePhotoSelectedResponseDto;
import com.muse_eum.app.photobook.dto.out.VideoRecordingResponseDto;
import com.muse_eum.app.photobook.vo.out.LivePhotoListResponseVo;
import com.muse_eum.app.photobook.vo.out.LivePhotoResponseVo;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public interface PhotobookMediaController {
    BaseResponse<Void> createLivePhoto(CustomUserDetails userDetails, LivePhotoRequestDto requestDto);

    BaseResponse<Void> createSmilePhoto(CustomUserDetails userDetails, SmilePhotoRequestDto requestDto);

    BaseResponse<Void> deleteSmilePhoto(Long photobookId, Long smilePhotoId, CustomUserDetails userDetails);

    BaseResponse<Void> createVideoRecording(CustomUserDetails userDetails, Long photobookId,
                                            RecordingRequestDto requestDto);

    BaseResponse<LivePhotoListResponseVo> getLivePhotoByArtist(
            CustomUserDetails userDetails, Long photobookId, String artistUuid);

    BaseResponse<Void> deleteLivePhoto(Long photobookId, Long livePhotoId, CustomUserDetails userDetails);

    BaseResponse<List<SmilePhotoSelectedResponseDto>> getSmilePhotoSelected(
            Long photobookId, CustomUserDetails userDetails);

    BaseResponse<SmilePhotoResponseDto> getSmileCandidates(
            Long photobookId, CustomUserDetails userDetails, String artistUuid);

    BaseResponse<Void> createSmilePhotoFinal(CustomUserDetails userDetails, SmilePhotoRequestDto requestDto);

    BaseResponse<List<SmilePhotoFinalResponseDto>> getFinalSmilePhoto(
            Long photobookId, String artist, CustomUserDetails userDetails);

    BaseResponse<List<VideoRecordingResponseDto>> getVideoRecording(Long photobookId, CustomUserDetails userDetails, String artist);
}
