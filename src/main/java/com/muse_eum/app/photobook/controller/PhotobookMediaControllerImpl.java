package com.muse_eum.app.photobook.controller;

import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.photobook.dto.in.LivePhotoRequestDto;
import com.muse_eum.app.photobook.service.PhotobookMediaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.ModelAttribute;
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

    @Operation(summary = "웃음 탐지 촬영본 저장(8장)")
    @PostMapping(value = "/captures/smile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse<?> registSmilePhoto(
            @RequestPart Long photobookId,
            @RequestPart String artistUuid,
            @RequestPart List<MultipartFile> images,
            @AuthenticationPrincipal UserDetails user
    ) {
        return new BaseResponse<>("촬영본 저장 성공");
    }


}
