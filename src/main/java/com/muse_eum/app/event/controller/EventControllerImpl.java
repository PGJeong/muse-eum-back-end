package com.muse_eum.app.event.controller;

import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.common.utils.CursorPage;
import com.muse_eum.app.event.dto.in.EventRequestDto;
import com.muse_eum.app.event.dto.out.EventInfoResponseDto;
import com.muse_eum.app.event.dto.out.EventResponseDto;
import com.muse_eum.app.event.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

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
            @RequestParam(value = "nextCursor", required = false) Long lastId,
            @RequestParam(value = "pageSize", required = false) Integer pageSize,
            @RequestParam(value = "pageNo", required = false) Integer pageNo
    ) {
        CursorPage<EventResponseDto> cursorPage = eventService.getAllEvents(keyword, sortBy, lastId, pageSize, pageNo);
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
            @RequestParam(value = "nextCursor", required = false) Long lastId,
            @RequestParam(value = "pageSize", required = false) Integer pageSize,
            @RequestParam(value = "pageNo", required = false) Integer pageNo
    ) {
        CursorPage<EventResponseDto> cursorPage = eventService.getMyEvents(
                keyword, user.getUuid(), sortBy, lastId, pageSize, pageNo);
        return new BaseResponse<>(
                CursorPage.toCursorPage(cursorPage, cursorPage.getContent()));
    }

    @Operation(summary = "행사 생성 (매니저만 가능)")
    @PostMapping(value = "", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse<?> getEvent(
            @AuthenticationPrincipal CustomUserDetails user,
            @ModelAttribute EventRequestDto requestDto
            ) {
        return new BaseResponse<>();
    }


//    @Operation(summary = "신분증과 회원정보 일치 여부 조회")
//    @GetMapping("/verify-identification")
//    public BaseResponse<?> searchVerifyIdentification(
//            @RequestBody VerificationRequestDto request,
//            @AuthenticationPrincipal CustomUserDetails user
//    ) {
//
//        return new BaseResponse<>(Map.of("isMatch", true));
//    }
//


//    @Operation(summary = "나의 행사 목록 조회 (JWT 기반 사용자 식별-팬, 매니저)")
//    @GetMapping("/myevents")
//    public BaseResponse<?> searchMyEvents(@AuthenticationPrincipal CustomUserDetails user) {
////        Long userId = user.getUserId();
////        if(user.getType() == "MANAGER") {} //  매니저일 때 행사 목록
//        // else {} // 팬일 때 행사 목록
//        List<Map<String, Object>> content = List.of(
//                Map.of("id", 1, "name", "태희의 팬사인회", "imageUrl", "https://image.ssafy.com/events/lth.jpg",
//                        "startAt", "2025-08-01T15:00:00", "endAt", "2025-08-01T16:00:00", "status", "WAITING"),
//                Map.of("id", 2, "name", "태진아 팬사인회", "imageUrl", "https://image.ssafy.com/events/tja.jpg",
//                        "startAt", "2025-08-01T15:00:00", "endAt", "2025-08-01T16:00:00", "status", "ENDED")
//        );
//        return new BaseResponse<>(Map.of("content", content, "nextCursor", 12, "hasNext", true, "pageSize", 10));
//    }
//
//    @Operation(summary = "대기 정보 조회 (매니저가 팬의 대기 정보를 조회)")
//    @GetMapping("/fans/waiting-info")
//    public BaseResponse<?> searchWaitingInfo(
////            @RequestBody String eventId,
//            @AuthenticationPrincipal CustomUserDetails user) {
//        // 팬의 대기 정보 조회
//        List<Map<String, Object>> fanInfo = List.of(
//                Map.of("waitingFanCount", 40, "order", 1, "fanUuid", "adfjlkjfwe:34jkh:213j"),
//                Map.of("waitingFanCount", 40, "order", 2, "fanUuid", "adfjlkjfwe:34jkh:213j"),
//                Map.of("waitingFanCount", 40, "order", 3, "fanUuid", "adfjlkjfwe:34jkh:213j")
//        );
//        return new BaseResponse<>(Map.of("eventFanCount", 50, "fanInfo", fanInfo));
//    }
//
//    @Operation(summary = "행사 공지사항 조회")
//    @GetMapping("/{eventId}/notices")
//    public BaseResponse<?> searchEventNoticeById(
//            @PathVariable Long eventId
//    ) {
//        return new BaseResponse<>(Map.of("notice", "text"));
//    }
//
//
//    @Operation(summary = "행사 참여 아티스트 목록 조회")
//    @GetMapping("/{eventId}/artists")
//    public BaseResponse<?> searchEventArtists(
//            @PathVariable Long eventId,
//            @AuthenticationPrincipal CustomUserDetails user
//    ) {
//        List<Map<String, Object>> content = List.of(
//                Map.of("artistUuid", "44444444-4444-4444-4444-444444444444", "name", "태희",
//                        "profileImg", "https://image.ssafy.com/artists/lth.jpg", "order", 1),
//                Map.of("artistUuid", "55555555-5555-5555-5555-555555555555", "name", "유진",
//                        "profileImg", "https://image.ssafy.com/artists/tja.jpg", "order", 2),
//                Map.of("artistUuid", "66666666-6666-6666-6666-666666666666", "name", "가람",
//                        "profileImg", "https://image.ssafy.com/artists/tja.jpg", "order", 3)
//        );
//        return new BaseResponse<>(Map.of("content", content, "groupName", "이태희와 아이들"));
//    }
//
//    @Operation(summary = "행사 참여 아티스트 목록 등록")
//    @PostMapping("/{eventId}/artists")
//    public BaseResponse<?> registEventArtists(@PathVariable Long eventId,
//                                              @AuthenticationPrincipal CustomUserDetails user) {
//
//        return new BaseResponse<>("행사 참여 아티스트 등록 완료");
//    }
//
//    @Operation(summary = "행사 정보 수정")
//    @PutMapping("/{eventId}")
//    public BaseResponse<?> updateEvent(@PathVariable Long eventId,
//                                       @RequestBody EventRegistOrUpdateRequestDto request,
//                                       @AuthenticationPrincipal CustomUserDetails user) {
//
//        return new BaseResponse<>();
//    }
//
//    @Operation(summary = "행사 참가 팬 목록 조회")
//    @GetMapping("/{eventId}/fans")
//    public BaseResponse<?> searchEventFans(@PathVariable Long eventId,
//                                           @AuthenticationPrincipal CustomUserDetails user) {
//        List<Map<String, Object>> data = List.of(
//                Map.of("uuid", "f120db3a-****-****-****-9dfb6cf85f18", "name", "정필교", "email", "pilkyo2000@naver.com",
//                        "nickname", "루피", "language", "ko", "phone", "01012345678", "birthDay", "2000-01-01", "order",
//                        1),
//                Map.of("uuid", "c3141b27-****-****-****-f8ebdd04e879", "name", "리승건", "email", "sglee1998@naver.com",
//                        "nickname", "라이언", "language", "en", "phone", "01088887777", "birthDay", "1995-05-05", "order",
//                        2)
//        );
//        return new BaseResponse<>(data);
//    }
//
//    @Operation(summary = "행사 참가 팬 목록 등록")
//    @PostMapping(value = "/{eventId}/fans", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
//    public BaseResponse<?> registEventFans(@PathVariable Long eventId,
//                                           @RequestPart MultipartFile file,
//                                           @AuthenticationPrincipal CustomUserDetails user) {
//
//        return new BaseResponse<>("행사 참가 팬 등록 완료");
//    }
//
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

//    @Operation(summary = "본인인증 오류 대응")
//    @PostMapping("/{eventId}/waiting-room")
//    public BaseResponse<?> handleIdentityError(@PathVariable Long eventId,
//                                               @AuthenticationPrincipal UserDetails user) {
//        return new BaseResponse<>();
//    }
}
