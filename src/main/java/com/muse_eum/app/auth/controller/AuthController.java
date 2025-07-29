package com.muse_eum.app.auth.controller;

import com.muse_eum.app.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.muse_eum.app.auth.dto.FanSignupRequest;
import com.muse_eum.app.common.entity.BaseResponse;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth/signup")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/fan")
    public ResponseEntity<BaseResponse> fanSignup(@RequestBody FanSignupRequest request) {
        UUID uuid = authService.fanSignup(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new BaseResponse(Map.of("uuid", uuid)));
    }
}
