package com.muse_eum.app.auth.service;

public interface EmailVerificationService {
    // 인증코드 발송
    void sendVerificationCode(String email);

    // 인증코드 검증
    void verifyCode(String email, String code);

    // 비밀번호 발송
    void sendPassword(String email, String password);
}
