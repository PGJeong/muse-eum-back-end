package com.muse_eum.app.auth.service;

import com.muse_eum.app.auth.utils.AuthenticationCodeGenerator;
import com.muse_eum.app.auth.utils.HTMLTemplateReader;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.exception.BaseException;
import com.muse_eum.app.smtp.dto.in.EmailSendRequestDto;
import com.muse_eum.app.smtp.service.SmtpService;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailVerificationServiceImpl implements EmailVerificationService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final SmtpService smtpService;

    // 인증코드 발송
    @Override
    public void sendVerificationCode(String email) {
        String code = AuthenticationCodeGenerator.generateCode();

        // 1. Redis에 저장
        Duration expireTime = Duration.ofMinutes(3); // 유효 시간 (3분)
        redisTemplate.opsForValue()
                .set("email_code:" + email, code, expireTime); // Redis에 저장 (Key: email, Value: code, TTL: 3분)

        // 2. 이메일 내용 구성
        String subject = "[MUSE:EUM] 이메일 인증코드입니다";

        String rawTemplate = HTMLTemplateReader.loadTemplateAsString("templates/email_verification_form.html");
        String content = rawTemplate.replace("${code}", code);

        EmailSendRequestDto emailSendRequestDto = EmailSendRequestDto.builder()
                .to(email)
                .subject(subject)
                .content(content)
                .build();

        // 3. 이메일 전송
        smtpService.sendEmail(emailSendRequestDto);
    }

    // 인증코드 검증
    @Override
    public void verifyCode(String email, String code) {
        Object storedCode = redisTemplate.opsForValue().get("email_code:" + email);

        if (storedCode == null) {
            throw new BaseException(BaseResponseStatus.EMAIL_VERIFICATION_CODE_NOT_FOUND);
        }

        if (!storedCode.toString().equals(code)) {
            throw new BaseException(BaseResponseStatus.EMAIL_VERIFICATION_CODE_MISMATCH);
        }

        // Redis에 인증완료 상태 저장
        redisTemplate.opsForValue().set("email_verified:" + email, "true", Duration.ofMinutes(5));

        // Redis에서 인증코드 삭제
        redisTemplate.delete("email_code:" + email);
    }

    // 비밀번호 발송
    @Override
    public void sendPassword(String email, String password) {
        String subject = "[MUSE:EUM] 아티스트 계정 비밀번호입니다";

        String rawTemplate = HTMLTemplateReader.loadTemplateAsString("templates/password_notification_form.html");
        String content = rawTemplate
                .replace("${email}", email)
                .replace("${password}", password);

        EmailSendRequestDto emailSendRequestDto = EmailSendRequestDto.builder()
                .to(email)
                .subject(subject)
                .content(content)
                .build();

        smtpService.sendEmail(emailSendRequestDto);
    }
}
