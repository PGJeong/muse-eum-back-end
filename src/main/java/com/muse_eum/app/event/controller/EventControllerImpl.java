package com.muse_eum.app.event.controller;

import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.common.utils.CursorPage;
import com.muse_eum.app.event.dto.in.ArtistEventRequestDto;
import com.muse_eum.app.event.dto.in.EventRequestDto;
import com.muse_eum.app.event.dto.in.EventUpdateRequestDto;
import com.muse_eum.app.event.dto.out.ArtistEventResponseDto;
import com.muse_eum.app.event.dto.out.EventInfoResponseDto;
import com.muse_eum.app.event.dto.out.EventResponseDto;
import com.muse_eum.app.event.dto.out.FanEventResponseDto;
import com.muse_eum.app.event.service.EventService;
import com.muse_eum.app.script.dto.out.GroupImageResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/v1/events")
@Tag(name = "Event API", description = "이벤트 관련 API")
public class EventControllerImpl implements EventController {

    private final EventService eventService;

    @Override
    @Operation(summary = "전체 행사 목록 페이지 조회 (검색어 있을 경우 필터링)")
    @GetMapping
    public BaseResponse<CursorPage<EventResponseDto>> getAllEvents(
            @RequestParam(required = false) String keyword,
            @Parameter(
                    description = "정렬 기준",
                    schema = @Schema(allowableValues = {"latest", "oldest"})
            )
            @RequestParam(defaultValue = "latest", value = "sortBy", required = false) String sortBy,
            @Parameter(
                    description = "행사 상태별 조회(전체, 대기중, 진행중, 완료)",
                    schema = @Schema(allowableValues = {"ALL", "WAITING", "ONGOING", "ENDED"})
            )
            @RequestParam(defaultValue = "ALL", value = "status", required = false) String status,
            @RequestParam(value = "nextCursor", required = false) Long lastId,
            @RequestParam(value = "pageSize", required = false) Integer pageSize,
            @RequestParam(value = "pageNo", required = false) Integer pageNo
    ) {
        CursorPage<EventResponseDto> cursorPage = eventService.getAllEvents(
                keyword, sortBy, status, lastId, pageSize, pageNo);
        return new BaseResponse<>(
                CursorPage.toCursorPage(cursorPage, cursorPage.getContent()));
    }

    @Override
    @Operation(summary = "행사 상세 정보 조회")
    @GetMapping("/{eventId}")
    public BaseResponse<EventInfoResponseDto> getEventById(@PathVariable Long eventId) {
        return new BaseResponse<>(eventService.getEventById(eventId));
    }

    @Override
    @Operation(summary = "나의 행사 목록 조회 (JWT 기반 사용자 식별-팬, 매니저)")
    @GetMapping("/my-events")
    public BaseResponse<CursorPage<EventResponseDto>> getMyEvents(
            @RequestParam(required = false) String keyword,
            @AuthenticationPrincipal CustomUserDetails user,
            @Parameter(
                    description = "정렬 기준",
                    schema = @Schema(allowableValues = {"latest", "oldest"})
            )
            @RequestParam(defaultValue = "latest", value = "sortBy", required = false) String sortBy,
            @Parameter(
                    description = "행사 상태별 조회(전체, 대기중, 진행중, 완료)",
                    schema = @Schema(allowableValues = {"ALL", "WAITING", "ONGOING", "ENDED"})
            )
            @RequestParam(defaultValue = "ALL", value = "status", required = false) String status,
            @RequestParam(value = "nextCursor", required = false) Long lastId,
            @RequestParam(value = "pageSize", required = false) Integer pageSize,
            @RequestParam(value = "pageNo", required = false) Integer pageNo
    ) {
        CursorPage<EventResponseDto> cursorPage = eventService.getMyEvents(
                keyword, user.getUuid(), sortBy, status, lastId, pageSize, pageNo);
        return new BaseResponse<>(
                CursorPage.toCursorPage(cursorPage, cursorPage.getContent()));
    }

    @Override
    @Operation(summary = "행사 생성 (매니저만 가능)")
    @PostMapping(value = "", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('MANAGER')")
    public BaseResponse<Void> createEvent(
            @AuthenticationPrincipal CustomUserDetails user,
            @ModelAttribute EventRequestDto requestDto
    ) {
        eventService.createEvent(user.getUuid(), requestDto);
        return new BaseResponse<>();
    }

    @Override
    @Operation(summary = "행사 공지사항 조회")
    @GetMapping("/{eventId}/notices")
    public BaseResponse<String> getEventNoticeById(
            @PathVariable Long eventId
    ) {
        return new BaseResponse<>(eventService.getEventNoticeById(eventId));
    }

    @Override
    @Operation(summary = "행사 참여 아티스트 목록 등록")
    @PostMapping("/{eventId}/artists")
    @PreAuthorize("hasAnyRole('MANAGER')")
    public BaseResponse<Void> createEventArtists(
            @PathVariable Long eventId,
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestBody List<ArtistEventRequestDto> requestDto
    ) {
        eventService.createEventArtists(eventId, requestDto);
        return new BaseResponse<>();
    }

    @Override
    @Operation(summary = "행사 참여 아티스트 목록 조회")
    @GetMapping("/{eventId}/artists")
    public BaseResponse<List<ArtistEventResponseDto>> getEventArtists(
            @PathVariable Long eventId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {

        return new BaseResponse<>(eventService.getEventArtists(eventId, user.getUuid()));
    }

    @Override
    @Operation(summary = "행사 정보 수정")
    @PutMapping(value = "/{eventId}")
    @PreAuthorize("hasAnyRole('MANAGER')")
    public BaseResponse<Void> updateEvent(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long eventId,
            @RequestBody EventUpdateRequestDto requestDto
    ) {
        log.info("requset : {}", requestDto.getName());
        eventService.updateEvent(user.getUuid(), eventId, requestDto);
        return new BaseResponse<>();
    }

    @Override
    @Operation(summary = "행사 이미지 수정")
    @PutMapping(value = "/{eventId}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('MANAGER')")
    public BaseResponse<Void> updateEventImage(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long eventId,
            @RequestPart(value = "image") MultipartFile image
    ) {
        eventService.updateEventImage(user.getUuid(), eventId, image);
        return new BaseResponse<>();
    }

    @Operation(summary = "행사 참가 팬 목록 조회")
    @GetMapping("/{eventId}/fans")
    @PreAuthorize("hasAnyRole('MANAGER')")
    public BaseResponse<List<FanEventResponseDto>> getEventFans(@PathVariable Long eventId,
                                                                @AuthenticationPrincipal CustomUserDetails user) {
        return new BaseResponse<>(eventService.getEventFans(eventId));
    }

    @Override
    @Operation(summary = "그룹 이미지 조회")
    @GetMapping("/{eventId}/group-image")
    @PreAuthorize("hasAnyRole('FAN')")
    public BaseResponse<String> getGroupImage(@PathVariable Long eventId,
                                              @AuthenticationPrincipal CustomUserDetails user) {

        return new BaseResponse<>(eventService.getGroupImage(eventId));
    }

//    @Operation(summary = "전체 영상통화 대화 내용 전달")
//    @PostMapping("/{eventId}/artist/{artistUuid}/transcripts")
//    public BaseResponse<?> registTranscript(
//            @PathVariable Long eventId,
//            @PathVariable String artistUuid,
//            @RequestBody TranscriptionRequest request,
//            @AuthenticationPrincipal CustomUserDetails user
//    ) {
//        return new BaseResponse<>("대화록 저장 성공");
//    }
}
