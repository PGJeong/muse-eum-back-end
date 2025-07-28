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

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/v1/photobooks")
public class PhotobookApiController {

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
        if (keyword != null) {
            // 포토북
        }
        String photobookList = """
                {
                  "total_count": 3",
                  "photobook_list": [
                    {
                      "photobook_id": 3,
                      "event_id" : 1,
                      "event_name": "블랙핑크 1집 팬사인회"
                    }, {
                      "photobook_id": 4,
                      "event_id" : 2,
                      "event_name": "에스파 1집 팬사인회"
                    }, {
                      "photobook_id": 5,
                      "event_id" : 3,
                      "event_name": "태희의 애착인형 1집 팬사인회"
                    }
                  ]
                }
                """;
        return new BaseResponse<>(photobookList);
    }

    @Operation(summary = "실시간 기념촬영 목록 조회")
    @GetMapping("/{photobook_id}/live")
    public BaseResponse<?> searchLivePhotoList(
            @PathVariable Long photobookId,
            @RequestParam String artist,
            @AuthenticationPrincipal UserDetails user
    ) {
        String livePhotoList = """
                {
                	"total_count" : 3,
                  "live_photo_list" : [
                		 {
                		  "artist_name" : "블랙핑크",
                		  "image_url" : "live_photo_with_blackpink.url",
                		  "type" :  "IMAGE"
                		  }
                	]
                }
                """;
        return new BaseResponse<>(livePhotoList);
    }

    @Operation(summary = "실시간 인생네컷 삭제")
    @DeleteMapping("/{photobook_id}/live/{live_photo_id}")
    public BaseResponse<?> deleteLivePhoto(
            @PathVariable Long photobookId,
            @PathVariable Long livePhotoId,
            @AuthenticationPrincipal UserDetails user
    ) {
        return new BaseResponse<>();
    }

    @Operation(summary = "웃음탐지 인생네컷 선택여부")
    @GetMapping("/{photobook_id}/smile/view-mode")
    public BaseResponse<?> searchIsSmilePhotoSelected(
            @PathVariable Long photobookId,
            @AuthenticationPrincipal UserDetails user
    ) {
        String livePhotoList = """
                {
                	"isSelected" : "true" 
                }
                """;
        return new BaseResponse<>();
    }

    @Operation(summary = "웃음탐지 인생네컷 아티스트별 선택 전 조회 (8장)")
    @GetMapping("/{photobook_id}/smile/candidates")
    public BaseResponse<?> searchSmileCandidates(
            @PathVariable Long photobookId,
            @AuthenticationPrincipal UserDetails user
    ) {
        String smileCandidates = """
                {
                  "live_photo_list" : [
                	  {
                			  "image_url" : "string"
                		}
                  ]
                }
                """;
        return new BaseResponse<>();
    }

    @Operation(summary = "웃음탐지 인생네컷 선택 후 저장 (1장)")
    @PostMapping(value = "/{photobook_id}/smile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse<?> registSmilePhoto(@PathVariable Long photobookId,
                                            @RequestPart String artistUuid,
                                            @RequestPart MultipartFile finalImage,
                                            @AuthenticationPrincipal UserDetails user) {
        return new BaseResponse<>();
    }

    @Operation(summary = "웃음탐지 네컷사진 선택 후 조회 (1장)")
    @GetMapping("/{photobook_id}/smile")
    public BaseResponse<?> searchSelectedSmilePhoto(
            @PathVariable Long photobookId,
            @RequestParam String view,
            @RequestParam String artist,
            @AuthenticationPrincipal UserDetails user
    ) {
        String smilePhoto = """
                {
                    "finalImageUrl" : "string",
                	"artistUuid" : "string",
                	"artistName" : "string"
                }
                """;
        return new BaseResponse<>(smilePhoto);
    }

    @Operation(summary = "영상통화 녹화본 조회")
    @GetMapping("/{photobook_id}/video")
    public BaseResponse<?> searchVideoRecording(
            @PathVariable Long photobookId,
            @RequestParam String view,
            @RequestParam String artist,
            @AuthenticationPrincipal UserDetails user
    ) {
        String answer = """
                {
                  "videoList" : [
                	  {
                		  "videoRecordingId" : 1,
                			"fileUrl" : "filessdjfakj.url",
                			"runTime" : "1:30"
                		}
                	]
                }
                """;
        return new BaseResponse<>();
    }

    @Operation(summary = "영상통화 녹화본 특정 구간 저장")
    @PostMapping(value = "/{photobookId}/videos/{video_recording_id}/clips", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse<?> registVideoClips(
            @PathVariable Long videoRecordingId,
            @AuthenticationPrincipal UserDetails user
    ) {
        return new BaseResponse<>();
    }
}
