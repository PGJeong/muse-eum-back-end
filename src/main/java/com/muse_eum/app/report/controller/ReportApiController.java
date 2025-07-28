package com.muse_eum.app.report.controller;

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
@RequestMapping("/api/v1/reports")
public class ReportApiController {
    @Operation(summary = "신고 유저 목록 조회")
    @GetMapping("/reported/users")
    public BaseResponse<?> searchReportedUsers(@RequestParam(required = false) String search,
                                               @RequestParam(required = false) String status,
                                               @RequestParam int page,
                                               @RequestParam int limit,
                                               @AuthenticationPrincipal UserDetails user) {
        String answer = """
                {
                  "status": "SUCCESS",
                  "message": "신고 유저 목록 조회 성공",
                  "data": {
                    "content": [
                      {
                        "report_id": 301,
                        "event_name": "에이티즈 팬사인회",
                        "fan_name": "김동규",
                        "keyword": "욕설",
                        "reported_at": "2025-07-25T14:30:00",
                        "is_checked": false
                      },
                      {
                        "report_id": 302,
                        "event_name": "에이티즈 팬사인회",
                        "fan_name": "김동규",
                        "keyword": "욕설",
                        "reported_at": "2025-07-25T14:31:00",
                        "is_checked": true
                      }
                    ],
                    "nextCursor": 302, // 현재 표시된 마지막 record의 index
                    "hasNext": true, // 다음 페이지가 있는지
                    "pageSize": 10 // 전체 페이지 수
                  }
                }
                """;
        return new BaseResponse<>(answer);
    }

    @Operation(summary = "신고 유저 상세 조회")
    @GetMapping("/report/{reportId}")
    public BaseResponse<?> searchReportDetail(@PathVariable Long reportId, @AuthenticationPrincipal UserDetails user) {
        String answer = """
                {
                  "status": "SUCCESS",
                  "message": "신고 상세 조회 성공",
                  "data": {
                    "event_name": "에이티즈 팬사인회",
                    "video_url": "https://video.ssafy.com/recordings/abcd1234.mp4",
                    "keyword": "욕설",
                    "artist_name": "지현",
                    "fan_name": "김동규",
                    "fan_email": "donggyu@example.com",
                    "reported_at": "2025-07-25T14:30:00"
                  }
                }
                """;
        return new BaseResponse<>(answer);
    }

    @Operation(summary = "신고 유저 차단 상태 변경")
    @PutMapping("/report/users/{user_uuid}/block")
    public BaseResponse<?> updateUserBlockStatus(@PathVariable("user_uuid") String userUuid, @AuthenticationPrincipal UserDetails user) {
        String answer = """
                {
                  "isBlocked": 1 
                }
                """;

        return new BaseResponse<>(answer);
    }
}
