package com.muse_eum.app.smtp.controller;

import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.smtp.dto.EmailSendRequestDto;
import com.muse_eum.app.smtp.service.SmtpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/smtp")
@RequiredArgsConstructor
public class SmtpController {

    private final SmtpService smtpService;

    @PostMapping("/send")
    public ResponseEntity<BaseResponse> sendEmail(@Valid @RequestBody EmailSendRequestDto request) {
        smtpService.sendEmail(request);

        return ResponseEntity.status(HttpStatus.OK)
                .body(new BaseResponse());
    }
}
