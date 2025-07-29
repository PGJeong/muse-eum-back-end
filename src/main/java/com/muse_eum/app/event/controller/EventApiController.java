package com.muse_eum.app.event.controller;

import com.muse_eum.app.artist.dto.request.TranscriptionRequest;
import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.event.dto.request.EventRegistOrUpdateRequest;
import com.muse_eum.app.event.dto.request.VerificationRequest;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/v1/events")
public class EventApiController {
//    @Operation(summary = "대기실 생성")
//    @PostMapping("/{eventId}/waiting-rooms")
//    public BaseResponse<?> registWaitingRoom(@AuthenticationPrincipal UserDetails user) {
//
//    }

    @Operation(summary = "신분증과 회원정보 일치 여부 조회")
    @GetMapping("/verify-identification")
    public BaseResponse<?> searchVerifyIdentification(
            @RequestBody VerificationRequest request,
            @AuthenticationPrincipal UserDetails user
    ) {

        return new BaseResponse<>(Map.of("isMatch", true));
    }

    @Operation(summary = "행사 생성 (매니저만 가능)")
    @PostMapping("")
    public BaseResponse<?> registEvent(
            @RequestBody EventRegistOrUpdateRequest request,
            @AuthenticationPrincipal UserDetails user
    ) {
        return new BaseResponse<>(Map.of("id", 1, "name", "태희의 팬사인회"));
    }

    @Operation(summary = "행사 상세 정보 조회")
    @GetMapping("/{eventId}")
    public BaseResponse<?> searchEventById(@PathVariable Long eventId) {
        // 행사 상세 정보 조회 로직
        Map<String, Object> event = Map.of(
                "managerUuid", "string",
                "name", "신영",
                "imageUrl", "test_image.jpeg",
                "startAt", "2025-01-01T12:00:00",
                "endAt", "2025-01-01T15:00:00",
                "breaktime", 10,
                "calltime", 90,
                "notice", "공지사항 내용이 여기 쭈우우우우우우우우욱 들어갈거에요~~~",
                "status", "WAITING"
        );
        return new BaseResponse<>(Map.of("event", event));
    }

    @Operation(summary = "전체 행사 목록 조회 (검색어 있을 경우 필터링)")
    @GetMapping
    public BaseResponse<?> searchAllEvents(@RequestParam(value = "search", required = false) String eventName) {
        List<Map<String, Object>> content = List.of(
                Map.of("id", 11, "name", "태희의 팬사인회", "imageUrl", "https://image.ssafy.com/events/lth.jpg",
                        "startAt", "2025-08-01T15:00:00", "endAt", "2025-08-01T16:00:00", "status", "WAITING"),
                Map.of("id", 12, "name", "태진아 팬사인회", "imageUrl", "https://image.ssafy.com/events/tja.jpg",
                        "startAt", "2025-08-01T15:00:00", "endAt", "2025-08-01T16:00:00", "status", "ENDED")
        );
        Map<String, Object> response = Map.of(
                "content", content,
                "nextCursor", 12,
                "hasNext", true,
                "pageSize", 10
        );
//        if (eventName != null && !eventName.isBlank()) {
//            // 검색어가 있을 경우: 이름으로 필터링된 행사 반환
//            return new BaseResponse<>(events);
//        }
        // 검색어가 없는 경우
        return new BaseResponse<>(response);
    }

    @Operation(summary = "나의 행사 목록 조회 (JWT 기반 사용자 식별)")
    @GetMapping("/myevents")
    public BaseResponse<?> searchMyEvents(@AuthenticationPrincipal UserDetails user) {
//        Long userId = user.getUserId();
        List<Map<String, Object>> content = List.of(
                Map.of("id", 11, "name", "태희의 팬사인회", "imageUrl", "https://image.ssafy.com/events/lth.jpg",
                        "startAt", "2025-08-01T15:00:00", "endAt", "2025-08-01T16:00:00", "status", "WAITING"),
                Map.of("id", 12, "name", "태진아 팬사인회", "imageUrl", "https://image.ssafy.com/events/tja.jpg",
                        "startAt", "2025-08-01T15:00:00", "endAt", "2025-08-01T16:00:00", "status", "ENDED")
        );
        return new BaseResponse<>(Map.of("content", content, "nextCursor", 12, "hasNext", true, "pageSize", 10));
    }

    @Operation(summary = "대기 정보 조회 (매니저가 팬의 대기 정보를 조회)")
    @GetMapping("/fans/waiting-info")
    public BaseResponse<?> searchWaitingInfo(
//            @RequestBody String eventId,
            @AuthenticationPrincipal UserDetails user) {
        // 팬의 대기 정보 조회
        List<Map<String, Object>> fanInfo = List.of(
                Map.of("waitingFanCount", 40, "order", 1, "fanUuid", "adfjlkjfwe:34jkh:213j"),
                Map.of("waitingFanCount", 40, "order", 2, "fanUuid", "adfjlkjfwe:34jkh:213j"),
                Map.of("waitingFanCount", 40, "order", 3, "fanUuid", "adfjlkjfwe:34jkh:213j")
        );
        return new BaseResponse<>(Map.of("eventFanCount", 50, "fanInfo", fanInfo));
    }

    @Operation(summary = "행사 공지사항 조회")
    @GetMapping("/{eventId}/notices")
    public BaseResponse<?> searchEventNoticeById(
            @PathVariable Long eventId
    ) {
        return new BaseResponse<>(Map.of("notice", "text"));
    }


    @Operation(summary = "행사 참여 아티스트 목록 조회")
    @GetMapping("/{eventId}/artists")
    public BaseResponse<?> searchEventArtists(
            @PathVariable Long eventId,
            @AuthenticationPrincipal UserDetails user
    ) {
        List<Map<String, Object>> content = List.of(
                Map.of("artistUuid", "cbf2aa31-xxxx-xxxx-xxxx-bd2c0c24c131", "name", "태희",
                        "profileImg", "https://image.ssafy.com/artists/lth.jpg", "order", 1),
                Map.of("artistUuid", "cbf2aa31-xxxx-xxxx-xxxx-bd2c0c24c131", "name", "유진",
                        "profileImg", "https://image.ssafy.com/artists/tja.jpg", "order", 2),
                Map.of("artistUuid", "cbf2aa31-xxxx-xxxx-xxxx-bd2c0c24c131", "name", "가람",
                        "profileImg", "https://image.ssafy.com/artists/tja.jpg", "order", 3)
        );
        return new BaseResponse<>(Map.of("content", content, "groupName", "이태희와 아이들"));
    }

    @Operation(summary = "행사 참여 아티스트 목록 등록")
    @PostMapping("/{eventId}/artists")
    public BaseResponse<?> registEventArtists(@PathVariable Long eventId,
                                              @AuthenticationPrincipal UserDetails user) {

        return new BaseResponse<>("행사 참여 아티스트 등록 완료");
    }

    @Operation(summary = "매니저 행사 목록 조회")
    @GetMapping
    public BaseResponse<?> searchManagerEvents(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestPart(value = "limit", required = false) Integer limit,
            @AuthenticationPrincipal UserDetails user) {
        List<Map<String, Object>> content = List.of(
                Map.of("id", 12, "name", "2025 태진아 팬미팅", "imageUrl", "https://image.ssafy.com/events/tja.jpg",
                        "startAt", "2025-09-01T18:00:00", "endAt", "2025-09-01T19:00:00", "status", "WAITING"),
                Map.of("id", 11, "name", "이태희와 아이들 팬사인회", "imageUrl", "https://image.ssafy.com/events/lth.jpg",
                        "startAt", "2025-08-15T14:00:00", "endAt", "2025-08-15T15:00:00", "status", "ENDED")
        );
        return new BaseResponse<>(Map.of("content", content, "nextCursor", 11, "hasNext", true, "pageSize", 10));

    }

    @Operation(summary = "행사 정보 수정")
    @PutMapping("/{eventId}")
    public BaseResponse<?> updateEvent(@PathVariable Long eventId,
                                       @RequestBody EventRegistOrUpdateRequest request,
                                       @AuthenticationPrincipal UserDetails user) {

        return new BaseResponse<>();
    }

    @Operation(summary = "행사 참가 팬 목록 조회")
    @GetMapping("/{eventId}/fans")
    public BaseResponse<?> searchEventFans(@PathVariable Long eventId,
                                           @AuthenticationPrincipal UserDetails user) {
        List<Map<String, Object>> data = List.of(
                Map.of("uuid", "f120db3a-****-****-****-9dfb6cf85f18", "name", "정필교", "email", "pilkyo2000@naver.com",
                        "nickname", "루피", "language", "ko", "phone", "01012345678", "birthDay", "2000-01-01", "order", 1),
                Map.of("uuid", "c3141b27-****-****-****-f8ebdd04e879", "name", "리승건", "email", "sglee1998@naver.com",
                        "nickname", "라이언", "language", "en", "phone", "01088887777", "birthDay", "1995-05-05", "order", 2)
        );
        return new BaseResponse<>(data);
    }

    @Operation(summary = "행사 참가 팬 목록 등록")
    @PostMapping(value = "/{eventId}/fans", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse<?> registEventFans(@PathVariable Long eventId,
                                           @RequestPart MultipartFile file,
                                           @AuthenticationPrincipal UserDetails user) {

        return new BaseResponse<>("행사 참가 팬 등록 완료");
    }

    @Operation(summary = "전체 영상통화 대화 내용 전달")
    @PostMapping("/{eventId}/artist/{artistUuid}/transcripts")
    public BaseResponse<?> registTranscript(
            @PathVariable Long eventId,
            @PathVariable String artistUuid,
            @RequestBody TranscriptionRequest request,
            @AuthenticationPrincipal UserDetails user
    ) {
        return new BaseResponse<>("대화록 저장 성공");
    }


//    @Operation(summary = "본인인증 오류 대응")
//    @PostMapping("/{eventId}/waiting-room")
//    public BaseResponse<?> handleIdentityError(@PathVariable Long eventId,
//                                               @AuthenticationPrincipal UserDetails user) {
//        return new BaseResponse<>();
//    }
}
