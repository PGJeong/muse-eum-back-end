package com.muse_eum.app.photobook.controller;

import com.fasterxml.jackson.databind.ser.Serializers.Base;
import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.photobook.dto.in.LivePhotoRequestDto;
import com.muse_eum.app.photobook.dto.in.RecordingRequestDto;
import com.muse_eum.app.photobook.dto.in.SmileDetectionSelectRequestDto;
import com.muse_eum.app.photobook.dto.out.SmileDetectionFinalResponseDto;
import com.muse_eum.app.photobook.dto.out.SmilePhotoResponseDto;
import com.muse_eum.app.photobook.dto.out.VideoRecordingResponseDto;
import com.muse_eum.app.photobook.vo.out.LivePhotoListResponseVo;
import java.util.List;
import org.springframework.stereotype.Controller;
import software.amazon.awssdk.services.s3.endpoints.internal.Value.Bool;

@Controller
public interface PhotobookMediaController {
    BaseResponse<Void> createLivePhoto(CustomUserDetails userDetails, LivePhotoRequestDto requestDto);

    BaseResponse<Void> createSmilePhoto(CustomUserDetails userDetails, SmileDetectionSelectRequestDto requestDto);

    BaseResponse<Void> createVideoRecording(CustomUserDetails userDetails, Long photobookId,
                                            RecordingRequestDto requestDto);

    BaseResponse<LivePhotoListResponseVo> getLivePhotoByArtist(
            CustomUserDetails userDetails, Long photobookId, String artistUuid);

    BaseResponse<Void> deleteLivePhoto(Long photobookId, Long livePhotoId, CustomUserDetails userDetails);

    BaseResponse<Boolean> getSmileDetectionSelected(Long photobookId, CustomUserDetails userDetails);

    BaseResponse<Boolean> updateSmileDetectionSelected(Long photobookId, CustomUserDetails userDetails);

    BaseResponse<SmilePhotoResponseDto> getSmileDetectionByEight(
            Long photobookId, CustomUserDetails userDetails, String artistUuid);

    BaseResponse<Void> createSmileDetectionFinal(CustomUserDetails userDetails, SmileDetectionSelectRequestDto requestDto);

    BaseResponse<List<SmileDetectionFinalResponseDto>> getSmileDetectionFinal(
            Long photobookId, String artist, CustomUserDetails userDetails);

    BaseResponse<List<VideoRecordingResponseDto>> getVideoRecording(Long photobookId, CustomUserDetails userDetails,
                                                                    String artist);
}
