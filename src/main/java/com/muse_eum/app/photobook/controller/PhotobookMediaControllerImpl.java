package com.muse_eum.app.photobook.controller;

import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.photobook.dto.in.LivePhotoRequestDto;
import com.muse_eum.app.photobook.dto.in.RecordingRequestDto;
import com.muse_eum.app.photobook.dto.in.SmilePhotoRequestDto;
import com.muse_eum.app.photobook.dto.out.LivePhotoResponseDto;
import com.muse_eum.app.photobook.service.PhotobookMediaService;
import com.muse_eum.app.photobook.vo.out.LivePhotoListResponseVo;
import com.muse_eum.app.photobook.vo.out.LivePhotoResponseVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/v1/photobooks")
@Tag(name = "Photobook API", description = "포토북 관련 API")
public class PhotobookMediaControllerImpl implements PhotobookMediaController {

    private final PhotobookMediaService photobookMediaService;

    @Override
    @Operation(summary = "실시간 동시 촬영본 저장")
    @PostMapping(value = "/captures/live", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse<Void> createLivePhoto(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @ModelAttribute LivePhotoRequestDto requestDto
    ) {
        photobookMediaService.createLiveImages(requestDto, userDetails.getUuid());
        return new BaseResponse<>();
    }

    @Override
    @Operation(summary = "웃음 탐지 촬영본 저장(8장)")
    @PostMapping(value = "/captures/smile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse<Void> createSmilePhoto(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @ModelAttribute SmilePhotoRequestDto requestDto
    ) {
        photobookMediaService.createSmileImage(requestDto, userDetails.getUuid());
        return new BaseResponse<>();
    }

    @Override
    @Operation(summary = "영상통화 녹화 저장")
    @PostMapping(value = "/{photobookId}/recording", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse<Void> createVideoRecording(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long photobookId,
            @ModelAttribute RecordingRequestDto requestDto
    ) {
        photobookMediaService.createRecordingVideo(userDetails.getUuid(), photobookId, requestDto);
        return new BaseResponse<>();
    }

    @Operation(summary = "실시간 기념촬영 목록 조회")
    @GetMapping("/{photobookId}/live")
    public BaseResponse<LivePhotoListResponseVo> getLivePhotoByArtist(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long photobookId,
            @RequestParam(value = "artistUuid", required = false) String artist
    ) {
        List<LivePhotoResponseVo> dtos;
        if (artist != null && !artist.isBlank()) {
            dtos = photobookMediaService.getLivePhotoList(userDetails.getUuid(), photobookId).stream()
                    .map(LivePhotoResponseDto::toVo).toList();

        }
        else {
            dtos = photobookMediaService
                    .getLivePhotoListByArtist(userDetails.getUuid(), photobookId, artist).stream()
                    .map(LivePhotoResponseDto::toVo).toList();
        }

        return new BaseResponse<>(LivePhotoListResponseVo.of(dtos));
    }
}
