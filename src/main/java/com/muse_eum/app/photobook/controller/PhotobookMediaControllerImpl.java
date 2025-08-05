package com.muse_eum.app.photobook.controller;

import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.photobook.dto.in.LivePhotoRequestDto;
import com.muse_eum.app.photobook.dto.in.RecordingRequestDto;
import com.muse_eum.app.photobook.dto.in.SmilePhotoRequestDto;
import com.muse_eum.app.photobook.dto.out.LivePhotoResponseDto;
import com.muse_eum.app.photobook.dto.out.SmilePhotoFinalResponseDto;
import com.muse_eum.app.photobook.dto.out.SmilePhotoResponseDto;
import com.muse_eum.app.photobook.dto.out.SmilePhotoSelectedResponseDto;
import com.muse_eum.app.photobook.dto.out.VideoRecordingResponseDto;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/v1/photobooks")
@Tag(name = "Photobook API", description = "포토북 관련 API")
public class PhotobookMediaControllerImpl implements PhotobookMediaController {

    private final PhotobookMediaService photobookMediaService;

    @Override
    @Operation(summary = "실시간 기념촬영 저장")
    @PostMapping(value = "/captures/live", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse<Void> createLivePhoto(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @ModelAttribute LivePhotoRequestDto requestDto
    ) {
        photobookMediaService.createLiveImages(requestDto, userDetails.getUuid());
        return new BaseResponse<>();
    }

    @Override
    @Operation(summary = "웃음탐지 이미지 저장(8장)")
    @PostMapping(value = "/captures/smile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse<Void> createSmilePhoto(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @ModelAttribute SmilePhotoRequestDto requestDto
    ) {
        photobookMediaService.createSmileImage(requestDto, userDetails.getUuid());
        return new BaseResponse<>();
    }

    @Override
    @Operation(summary = "웃음탐지 이미지 삭제(8장)")
    @DeleteMapping(value = "/{photobookId}/smile/{smilePhotoId}")
    public BaseResponse<Void> deleteSmilePhoto(
            @PathVariable Long photobookId,
            @PathVariable Long smilePhotoId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        photobookMediaService.deleteSmilePhoto(photobookId, smilePhotoId, userDetails.getUuid());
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
        List<LivePhotoResponseVo> dtos = photobookMediaService.getLivePhotoList(userDetails.getUuid(), photobookId,
                        artist).stream()
                .map(LivePhotoResponseDto::toVo).toList();

        return new BaseResponse<>(LivePhotoListResponseVo.of(dtos));
    }

    @Override
    @Operation(summary = "실시간 기념촬영 삭제")
    @DeleteMapping("/{photobookId}/live/{livePhotoId}")
    public BaseResponse<Void> deleteLivePhoto(
            @PathVariable Long photobookId,
            @PathVariable Long livePhotoId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        photobookMediaService.deleteLivePhoto(photobookId, livePhotoId, userDetails.getUuid());
        return new BaseResponse<>();
    }


    @Operation(summary = "웃음탐지 이미지 선택여부 조회")
    @GetMapping("/{photobookId}/smile/view-mode")
    public BaseResponse<List<SmilePhotoSelectedResponseDto>> getSmilePhotoSelected(
            @PathVariable Long photobookId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return new BaseResponse<>(photobookMediaService.getSmilePhotoSelected(photobookId, userDetails.getUuid()));
    }

    @Override
    @Operation(summary = "웃음탐지 이미지 아티스트별 선택 전 조회 (8장)")
    @GetMapping("/{photobookId}/smile/candidates")
    public BaseResponse<SmilePhotoResponseDto> getSmileCandidates(
            @PathVariable Long photobookId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam String artistUuid
    ) {
        return new BaseResponse<>(
                photobookMediaService.getSmileCandidates(photobookId, userDetails.getUuid(), artistUuid));

    }


    @Override
    @Operation(summary = "웃음탐지 이미지 선택 후 저장 (1장)")
    @PostMapping(value = "/smile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse<Void> createSmilePhotoFinal(@AuthenticationPrincipal CustomUserDetails userDetails,
                                                    @ModelAttribute SmilePhotoRequestDto requestDto) {
        photobookMediaService.createSmilePhotoFinal(userDetails.getUuid(), requestDto);
        return new BaseResponse<>();
    }

    @Override
    @Operation(summary = "웃음탐지 네컷사진 선택 후 조회 (각 멤버 당 1장)")
    @GetMapping("/{photobookId}/smile")
    public BaseResponse<List<SmilePhotoFinalResponseDto>> getFinalSmilePhoto(
            @PathVariable Long photobookId,
            @RequestParam(value = "artist", required = false) String artist,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return new BaseResponse<>(photobookMediaService.getFinalSmilePhoto(
                photobookId, artist, userDetails.getUuid()));
    }

    @Operation(summary = "영상통화 녹화본 조회")
    @GetMapping(value = "/photobooks/{photobookId}/video")
    public BaseResponse<List<VideoRecordingResponseDto>> getVideoRecording(
            @PathVariable Long photobookId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam(value = "artist", required = false) String artist
    ) {

        return new BaseResponse<>(photobookMediaService.getVideoRecording(
                photobookId, userDetails.getUuid(), artist));
    }
}
