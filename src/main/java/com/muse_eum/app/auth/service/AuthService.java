package com.muse_eum.app.auth.service;

import com.muse_eum.app.auth.dto.FanSignupRequest;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    public String signup(FanSignupRequest request) {
        // TODO: 이메일 중복 검사
        // TODO: 비밀번호 암호화
        // TODO: User + FanProfile 저장
        // TODO: UUID 반환

        return "임시UUID";
    }
}
