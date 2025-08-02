package com.muse_eum.app.auth.service;

import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.exception.BaseException;
import com.muse_eum.app.smtp.dto.EmailSendRequestDto;
import com.muse_eum.app.smtp.service.SmtpService;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailVerificationService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final SmtpService smtpService;

    // 인증코드 발송
    public void sendVerificationCode(String email) {
        String code = generateCode();

        // 1. Redis에 저장
        Duration expireTime = Duration.ofMinutes(3); // 유효 시간 (3분)
        redisTemplate.opsForValue()
                .set("email_code:" + email, code, expireTime); // Redis에 저장 (Key: email, Value: code, TTL: 3분)

        // 2. 이메일 내용 구성
        String subject = "[MUSE:EUM] 이메일 인증 코드입니다";

        String rawTemplate = loadTemplateAsString("templates/email_verification_form.html");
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
    public void verifyCode(String email, String code) {
        Object storedCode = redisTemplate.opsForValue().get(email);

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

    // (Util) 인증코드 생성
    private String generateCode() {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            int digit = (int) (Math.random() * 10); // 0~9
            code.append(digit);
        }
        return code.toString();
    }

    // (Util) HTML 템플릿 읽기
    private String loadTemplateAsString(String templatePath) {
        try {
            Resource resource = new ClassPathResource(templatePath);
            InputStream inputStream = resource.getInputStream();
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new BaseException(BaseResponseStatus.MAIL_SEND_FAIL);
        }
    }
}
