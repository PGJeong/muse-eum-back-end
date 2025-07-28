package com.muse_eum.app.photobook.controller;

import com.muse_eum.app.common.entity.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/v1/photobooks")
public class PhotobookApiController {

    @Operation(summary = "실시간 동시 촬영본 저장")
    @PostMapping(value = "/captures/live", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse<?> registLivePhoto (
            @RequestPart Long photobookId,
            @RequestPart String artistUuid,
            @RequestPart MultipartFile image,
            @AuthenticationPrincipal UserDetails user
    ) {
        return new BaseResponse<>("촬영본 저장 성공");
    }

    @Operation(summary = "웃음 탐지 촬영본 저장(8장)")
    @PostMapping(value = "/captures/smile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse<?> registSmilePhoto (
            @RequestPart Long photobookId,
            @RequestPart String artistUuid,
            @RequestPart List<MultipartFile> images,
            @AuthenticationPrincipal UserDetails user
    ) {
        return new BaseResponse<>("촬영본 저장 성공");
    }

    @Operation(summary = "영상통화 녹화 저장")
    @PostMapping(value = "/{photobookId}/recording", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse<?> registVideoRecording(
            @PathVariable Long photobookId,
            @RequestPart String artistUuid,
            @RequestPart MultipartFile video,
            @RequestPart String type,
            @AuthenticationPrincipal UserDetails user
    ) {

        return new BaseResponse<>("녹화본 저장 성공");
    }


    @Operation(summary = "포토북 생성")
    @PostMapping("/events/{eventId}")
    public BaseResponse<?> registPhotobook(
            @PathVariable Long eventId,
            @AuthenticationPrincipal UserDetails user
    ) {
        return new BaseResponse<>();
    }

    @Operation(summary = "포토북 목록 조회")
    @GetMapping
    public BaseResponse<?> searchPhotobookList(@RequestParam(required = false) String keyword,
                                               @AuthenticationPrincipal UserDetails user) {

        List<Map<String, Object>> photobooks = List.of(
                Map.of("photobookId", 3, "eventId", 1, "eventName", "블랙핑크 1집 팬사인회"),
                Map.of("photobookId", 4, "eventId", 2, "eventName", "에스파 1집 팬사인회"),
                Map.of("photobookId", 5, "eventId", 3, "eventName", "태희의 애착인형 1집 팬사인회")
        );
        return new BaseResponse<>(Map.of("totalCount", 3, "photobookList", photobooks));
    }

    @Operation(summary = "실시간 기념촬영 목록 조회")
    @GetMapping("/{photobook_id}/live")
    public BaseResponse<?> searchLivePhotoList(
            @PathVariable Long photobookId,
            @RequestParam String artist,
            @AuthenticationPrincipal UserDetails user
    ) {
        List<Map<String, Object>> livePhotos = List.of(
                Map.of("artistName", "블랙핑크", "imageUrl", "live_photo_with_blackpink.url", "type", "IMAGE")
        );
        return new BaseResponse<>(Map.of("totalCount", 3, "livePhotoList", livePhotos));
    }

    @Operation(summary = "실시간 인생네컷 삭제")
    @DeleteMapping("/{photobook_id}/live/{live_photo_id}")
    public BaseResponse<?> deleteLivePhoto(
            @PathVariable Long photobookId,
            @PathVariable Long livePhotoId,
            @AuthenticationPrincipal UserDetails user
    ) {
        return new BaseResponse<>("삭제 완료");
    }

    @Operation(summary = "웃음탐지 인생네컷 선택여부")
    @GetMapping("/{photobook_id}/smile/view-mode")
    public BaseResponse<?> searchIsSmilePhotoSelected(
            @PathVariable Long photobookId,
            @AuthenticationPrincipal UserDetails user
    ) {
        return new BaseResponse<>(Map.of("isSelected", true));
    }

    @Operation(summary = "웃음탐지 인생네컷 아티스트별 선택 전 조회 (8장)")
    @GetMapping("/{photobook_id}/smile/candidates")
    public BaseResponse<?> searchSmileCandidates(
            @PathVariable Long photobookId,
            @AuthenticationPrincipal UserDetails user
    ) {
        List<Map<String, String>> candidates = List.of(
                Map.of("imageUrl", "string")
        );
        return new BaseResponse<>(Map.of("photobookId", 1, "artistUuId", "werqoweisa", "livePhotoList", candidates));

    }

    @Operation(summary = "웃음탐지 인생네컷 선택 후 저장 (1장)")
    @PostMapping(value = "/{photobook_id}/smile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse<?> registSmilePhoto(@PathVariable Long photobookId,
                                            @RequestPart String artistUuid,
                                            @RequestPart MultipartFile finalImage,
                                            @AuthenticationPrincipal UserDetails user) {
        return new BaseResponse<>("저장 완료");
    }

    @Operation(summary = "웃음탐지 네컷사진 선택 후 조회 (각 멤버 당 1장)")
    @GetMapping("/{photobook_id}/smile")
    public BaseResponse<?> searchSelectedSmilePhoto(
            @PathVariable Long photobookId,
            @RequestParam String view,
            @RequestParam(required = false)  String artist,
            @AuthenticationPrincipal UserDetails user
    ) {
        List<Map<String, String>> photos = List.of(
                Map.of("finalImageUrl", "string", "artistUuid", "string", "artistName", "string")
        );
        return new BaseResponse<>(Map.of("smilePhotoList", photos));
    }

    @Operation(summary = "영상통화 녹화본 조회")
    @GetMapping("/{photobook_id}/video")
    public BaseResponse<?> searchVideoRecording(
            @PathVariable Long photobookId,
            @RequestParam String view,
            @RequestParam String artist,
            @AuthenticationPrincipal UserDetails user
    ) {
        List<Map<String, Object>> videoList = List.of(
                Map.of("videoRecordingId", 1, "fileUrl", "filessdjfakj.url", "runTime", "1:30")
        );
        return new BaseResponse<>(Map.of("videoList", videoList));
    }

    @Operation(summary = "영상통화 녹화본 특정 구간 저장")
    @PostMapping(value = "/{photobookId}/videos/{video_recording_id}/clips", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse<?> registVideoClips(
            @PathVariable Long videoRecordingId,
            @AuthenticationPrincipal UserDetails user
    ) {
        return new BaseResponse<>("영상 클립 저장 완료");
    }
}
