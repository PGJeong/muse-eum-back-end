package com.muse_eum.app.event.controller;

import com.muse_eum.app.common.entity.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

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
    @GetMapping("verify-identification")
    public BaseResponse<?> searchVerifyIdentification(@AuthenticationPrincipal UserDetails user) {
        String answer = """
                {
                  "is_match" : "boolean"
                }
                """;
        return new BaseResponse<>(answer);
    }

    @Operation(summary = "행사 생성 (매니저만 가능)")
    @PostMapping("")
    public BaseResponse<?> registEvent(@AuthenticationPrincipal UserDetails user) {
        return new BaseResponse<>();
    }

    @Operation(summary = "행사 상세 정보 조회")
    @GetMapping("/{eventId}")
    public BaseResponse<?> searchEventById(@PathVariable Long eventId) {
        // 행사 상세 정보 조회 로직
        String event = """
                {
                	"event": {
                	  "managerUuid" : "string",
                	  "name" : "string",
                	  "imageUrl": "test_image.jpeg",
                	  "startAt": "2025-01-01T12:00:00",
                	  "endAt": "2025-01-01T15:00:00",
                	  "breaktime": 10,
                	  "calltime": 90,
                	  "notice": "공지사항",
                	  "status", "WAITING"
                	  }
                }
                """;
        return new BaseResponse<>(event);
    }

    @Operation(summary = "전체 행사 목록 조회 (검색어 있을 경우 필터링)")
    @GetMapping
    public BaseResponse<?> searchAllEvents(@RequestParam(value = "search", required = false) String eventName) {
        String events = """
                 {
                    "content": [
                      {
                        "id": 11,
                        "name": "태희의 팬사인회",
                        "image_url": "https://image.ssafy.com/events/lth.jpg",
                        "start_at": "2025-08-01T15:00:00",
                        "end_at": "2025-08-01T16:00:00",
                        "status": "WAITING"
                      },
                      {
                        "id": 12,
                        "name": "태진아 팬사인회",
                        "image_url": "https://image.ssafy.com/events/tja.jpg",
                        "start_at": "2025-08-01T15:00:00",
                        "end_at": "2025-08-01T16:00:00",
                        "status": "ENDED"
                      }
                    ],
                    "nextCursor": 12,
                    "hasNext": true,
                    "pageSize": 10
                }
                """;
        if (eventName != null && !eventName.isBlank()) {
            // 검색어가 있을 경우: 이름으로 필터링된 행사 반환
            return new BaseResponse<>(events);
        }
        // 검색어 없을 경우: 전체 행사 목록 반환
        return new BaseResponse<>(events);
    }

    @Operation(summary = "나의 행사 목록 조회 (JWT 기반 사용자 식별)")
    @GetMapping("/myevents")
    public BaseResponse<?> searchMyEvents(@AuthenticationPrincipal UserDetails user) {
//        Long userId = user.getUserId();
        String myEvents = """
                {
                  "status": "SUCCESS",
                  "message": "나의 행사 목록 조회 성공",
                  "data": {
                    "content": [
                      {
                        "id": 11,
                        "name": "태희의 팬사인회",
                        "image_url": "https://image.ssafy.com/events/lth.jpg",
                        "start_at": "2025-08-01T15:00:00",
                        "end_at": "2025-08-01T16:00:00",
                        "status": "WAITING"
                      },
                      {
                        "id": 12,
                        "name": "태진아 팬사인회",
                        "image_url": "https://image.ssafy.com/events/tja.jpg",
                        "start_at": "2025-08-01T15:00:00",
                        "end_at": "2025-08-01T16:00:00",
                        "status": "ENDED"
                      }
                    ],
                    "nextCursor": 12,
                    "hasNext": true,
                    "pageSize": 10
                  }
                }
                """;
        return new BaseResponse<>(myEvents);
    }

    @Operation(summary = "대기 정보 조회 (매니저가 팬의 대기 정보를 조회)")
    @GetMapping("/fans/waiting-info")
    public BaseResponse<?> searchWaitingInfo(
//            @RequestBody String eventId,
            @AuthenticationPrincipal UserDetails user) {
        // 팬의 대기 정보 조회
        String answer = """
                {
                	"event_fan_count" : 50,
                  "info" : [
                	  {
                		  "waiting_fan_count" : 40,
                		  "order" : 50,
                		  "fan_uuid" : "adfjlkjfwe:34jkh:213j"
                		}
                }
                """;
        return new BaseResponse<>(answer);
    }

    @Operation(summary = "행사 공지사항 조회")
    @GetMapping("/{eventId}/notices")
    public BaseResponse<?> searchEventNoticeById(
            @PathVariable Long eventId
    ) {
        String answer = """
                {
                  "notice" : "text"
                }
                """;
        return new BaseResponse<>(answer);
    }


    @Operation(summary = "행사 참여 아티스트 목록 조회")
    @GetMapping("/{eventId}/artists")
    public BaseResponse<?> searchEventArtists(
            @PathVariable Long eventId,
            @AuthenticationPrincipal UserDetails user
    ) {
        String answer = """
                {
                  "status": "SUCCESS",
                  "message": "행사 참여 아티스트 목록 조회 성공",
                  "data": {
                	  "content": [
                	    {
                	      "artist_uuid": "cbf2aa31-xxxx-xxxx-xxxx-bd2c0c24c131",
                	      "name": "태희",
                	      "profile_img": "https://image.ssafy.com/artists/lth.jpg",
                	      "order": 1
                	    },
                	    {
                	      "artist_uuid": "cbf2aa31-xxxx-xxxx-xxxx-bd2c0c24c131",
                	      "name": "유진",
                	      "profile_img": "https://image.ssafy.com/artists/tja.jpg",
                	      "order": 2
                	    },
                	    {
                	      "artist_uuid": "cbf2aa31-xxxx-xxxx-xxxx-bd2c0c24c131",
                	      "name": "가람",
                	      "profile_img": "https://image.ssafy.com/artists/tja.jpg",
                	      "order": 3
                	    }
                	  ],
                	  "group_name": "이태희와 아이들",
                  }
                }
                """;

        return new BaseResponse<>(answer);
    }

    @Operation(summary = "행사 참여 아티스트 목록 등록")
    @PostMapping("/{eventId}/artists")
    public BaseResponse<?> registEventArtists(@PathVariable Long eventId,
                                              @AuthenticationPrincipal UserDetails user) {

        return new BaseResponse<>();
    }

    @Operation(summary = "매니저 행사 목록 조회")
    @GetMapping
    public BaseResponse<?> searchManagerEvents(@AuthenticationPrincipal UserDetails user) {
        String answer = """
                {
                  "status": "SUCCESS",
                  "message": "매니저 행사 목록 조회 성공",
                  "data": {
                    "content": [
                      {
                        "id": 12,
                        "name": "2025 태진아 팬미팅",
                        "image_url": "https://image.ssafy.com/events/tja.jpg",
                        "start_at": "2025-09-01T18:00:00",
                        "end_at": "2025-09-01T19:00:00",
                        "status": "WAITING"
                      },
                      {
                        "id": 11,
                        "name": "이태희와 아이들 팬사인회",
                        "image_url": "https://image.ssafy.com/events/lth.jpg",
                        "start_at": "2025-08-15T14:00:00",
                        "end_at": "2025-08-15T15:00:00",
                        "status": "ENDED"
                      }
                    ],
                    "nextCursor": 11, // 현재 표시된 마지막 record의 index
                    "hasNext": true, // 다음 페이지가 있는지
                    "pageSize": 10 // 전체 페이지 수
                  }
                }
                """;
        return new BaseResponse<>(answer);
    }

    @Operation(summary = "행사 정보 수정")
    @PutMapping("/{eventId}")
    public BaseResponse<?> updateEvent(@PathVariable Long eventId,
                                       @AuthenticationPrincipal UserDetails user) {

        return new BaseResponse<>();
    }

    @Operation(summary = "행사 참가 팬 목록 조회")
    @GetMapping("/{eventId}/fans")
    public BaseResponse<?> searchEventFans(@PathVariable Long eventId,
                                           @AuthenticationPrincipal UserDetails user) {
        String answer = """
                {
                  "status": "SUCCESS",
                  "message": "행사 참가 팬 목록 조회 성공",
                  "data": [
                    {
                      "uuid": "f120db3a-****-****-****-9dfb6cf85f18",
                      "name": "정필교",
                      "email": "pilkyo2000@naver.com",
                      "nickname": "루피",
                      "language": "ko",
                      "phone": "01012345678",
                      "birth_date": "2000-01-01",
                      "order": 1
                    },
                    {
                      "uuid": "c3141b27-****-****-****-f8ebdd04e879",
                      "name": "리승건",
                      "email": "sglee1998@naver.com",
                      "nickname": "라이언",
                      "language": "en",
                      "phone": "01088887777",
                      "birth_date": "1995-05-05",
                      "order": 2
                    }
                  ]
                }
                """;
        return new BaseResponse<>();
    }

    @Operation(summary = "행사 참가 팬 목록 등록")
    @PostMapping("/{eventId}/fans")
    public BaseResponse<?> registEventFans(@PathVariable Long eventId,
                                           @AuthenticationPrincipal UserDetails user) {

        return new BaseResponse<>();
    }


//    @Operation(summary = "본인인증 오류 대응")
//    @PostMapping("/{eventId}/waiting-room")
//    public BaseResponse<?> handleIdentityError(@PathVariable Long eventId,
//                                               @AuthenticationPrincipal UserDetails user) {
//        return new BaseResponse<>();
//    }
}
