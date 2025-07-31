package com.muse_eum.app.report.controller;

import com.muse_eum.app.common.entity.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/v1/reports")
public class ReportApiController {

    @Operation(summary = "신고 생성")
    @PostMapping("/fans/{fanUuId}")
    public BaseResponse<?> registReport(
            @PathVariable String fanUuId,
            @RequestParam String keyword,
            @AuthenticationPrincipal UserDetails user
    ) {
        return new BaseResponse<>("신고 생성 성공");

    }

    @Operation(summary = "신고 유저 목록 조회")
    @GetMapping("/reported/users")
    public BaseResponse<?> searchReportedUsers(@RequestParam(required = false) String search,
                                               @RequestParam(required = false) String status,
                                               @RequestParam int page,
                                               @RequestParam int limit,
                                               @AuthenticationPrincipal UserDetails user) {
        List<Map<String, Object>> content = List.of(
                Map.of("reportId", 301, "eventName", "에이티즈 팬사인회", "fanName", "김동규",
                        "keyword", "욕설", "reportedAt", "2025-07-25T14:30:00", "isChecked", false),
                Map.of("reportId", 302, "eventName", "에이티즈 팬사인회", "fanName", "김동규",
                        "keyword", "욕설", "reportedAt", "2025-07-25T14:31:00", "isChecked", true)
        );
        Map<String, Object> data = Map.of(
                "content", content,
                "nextCursor", 302,
                "hasNext", true,
                "pageSize", 10
        );
        return new BaseResponse<>(data);
    }

    @Operation(summary = "신고 유저 상세 조회")
    @GetMapping("/report/{reportId}")
    public BaseResponse<?> searchReportDetail(@PathVariable Long reportId, @AuthenticationPrincipal UserDetails user) {
        Map<String, Object> data = Map.of(
                "eventName", "에이티즈 팬사인회",
                "videoUrl", "https://video.ssafy.com/recordings/abcd1234.mp4",
                "keyword", "욕설",
                "artistName", "지현",
                "fanName", "김동규",
                "fanEmail", "donggyu@example.com",
                "reportedAt", "2025-07-25T14:30:00"
        );
        return new BaseResponse<>(data);
    }

    @Operation(summary = "신고 유저 차단 상태 변경")
    @PutMapping("/report/users/{user_uuid}/block")
    public BaseResponse<?> updateUserBlockStatus(@PathVariable("user_uuid") String userUuid,
                                                 @AuthenticationPrincipal UserDetails user) {
        return new BaseResponse<>(Map.of("isBlocked", true));
    }
}
