package com.muse_eum.app.photobook.controller;

import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.photobook.dto.in.LivePhotoRequestDto;
import com.muse_eum.app.photobook.dto.in.RecordingRequestDto;
import com.muse_eum.app.photobook.dto.in.SmilePhotoRequestDto;
import com.muse_eum.app.photobook.service.PhotobookMediaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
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
            @RequestHeader("uuid") String uuid,
            @ModelAttribute LivePhotoRequestDto requestDto
    ) {
        photobookMediaService.createLiveImages(requestDto, uuid);
        return new BaseResponse<>();
    }

    @Override
    @Operation(summary = "웃음 탐지 촬영본 저장(8장)")
    @PostMapping(value = "/captures/smile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse<Void> createSmilePhoto(
            @RequestHeader("uuid") String uuid,
            @ModelAttribute SmilePhotoRequestDto requestDto
    ) {
        photobookMediaService.createSmileImage(requestDto, uuid);
        return new BaseResponse<>();
    }

    @Override
    @Operation(summary = "영상통화 녹화 저장")
    @PostMapping(value = "/{photobookId}/recording", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse<Void> createVideoRecording(
            @RequestHeader("uuid") String uuid,
            @PathVariable Long photobookId,
            @ModelAttribute RecordingRequestDto requestDto
    ) {
        photobookMediaService.createRecordingVideo(uuid, photobookId, requestDto);
        return new BaseResponse<>();
    }

}
