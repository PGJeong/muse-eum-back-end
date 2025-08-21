package com.muse_eum.app.auth.controller;

import com.muse_eum.app.auth.service.RefreshTokenService;
import com.muse_eum.app.common.entity.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/performance-test")
@RequiredArgsConstructor
public class PerformanceTestController {

    private final RefreshTokenService refreshTokenService;

    @PostMapping("/save")
    @Operation(summary = "토큰 저장 테스트")
    public BaseResponse<Void> testSavePerformance(@RequestBody Map<String, String> request) {
        refreshTokenService.saveRefreshToken(request.get("uuid"), request.get("token"));
        return new BaseResponse<>();
    }

    @GetMapping("/inquiry")
    @Operation(summary = "토큰 조회 테스트")
    public BaseResponse<Void> testInquiryPerformance(@RequestParam String uuid) {
        refreshTokenService.inquiryRefreshToken(uuid);
        return new BaseResponse<>();
    }

    @DeleteMapping("/delete")
    @Operation(summary = "토큰 삭제 테스트")
    public BaseResponse<Void> testDeletePerformance(@RequestParam String uuid) {
        refreshTokenService.deleteRefreshToken(uuid);
        return new BaseResponse<>();
    }
}
