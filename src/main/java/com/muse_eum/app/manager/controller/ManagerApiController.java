package com.muse_eum.app.manager.controller;

import com.muse_eum.app.common.entity.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/v1/managers")
public class ManagerApiController {

    @Operation(summary="아티스트 그룹 이미지 조회 (대기실)")
    @GetMapping("/group-image")
    public BaseResponse<?> searchGroupImage() {
        // 그룹 사진 조회 로직
        return new BaseResponse<>(Map.of("groupImg", "test_image.jpeg"));
    }



}
