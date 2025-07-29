package com.muse_eum.app.auth.controller;

import com.muse_eum.app.auth.dto.LoginRequest;
import com.muse_eum.app.auth.dto.LoginResponse;
import com.muse_eum.app.auth.dto.SignupResponse;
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
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("login")
    public ResponseEntity<BaseResponse> login(@RequestBody LoginRequest request) {
        LoginResponse loginResponse = authService.login(request);

        return ResponseEntity.status(HttpStatus.OK)
                .body(new BaseResponse(loginResponse));
    }

    @PostMapping("/signup/fan")
    public ResponseEntity<BaseResponse> fanSignup(@RequestBody FanSignupRequest request) {
        SignupResponse signupResponse = authService.fanSignup(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new BaseResponse(signupResponse));
    }
}
