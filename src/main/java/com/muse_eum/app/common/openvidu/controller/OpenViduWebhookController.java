package com.muse_eum.app.common.openvidu.controller;

import com.muse_eum.app.common.openvidu.dto.OpenViduWebhookDto;
import com.muse_eum.app.common.openvidu.service.OpenViduWebhookService;
import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/openvidu-webhook/")
@RequiredArgsConstructor
@Slf4j
public class OpenViduWebhookController {
    private final OpenViduWebhookService openViduWebhookService;

    @Value("${openvidu.secret}")
    private String OPENVIDU_SECRET;

    @PostMapping
    public BaseResponse<Void> receive(@RequestHeader("Authorization") String auth,
                                      @RequestBody OpenViduWebhookDto payload) {

        String token = null;
        if (auth != null && auth.startsWith("Bearer ")) {
            token = auth.substring(7); // "Bearer " 제거
        }

        // 권한 검증
        if (!token.equals(OPENVIDU_SECRET)) {
            log.error("[openvidu webhook controller] _ openvidu 권한 없음");
            return new BaseResponse<>(BaseResponseStatus.NO_ACCESS_AUTHORITY);
        }

        log.info("[OpenVidu Webhook] 원본 JSON: {}", payload.toString());

//            return ResponseEntity.status(401).build();
        log.info("[openvidu controller] : openvidu 이벤트 수신 : payload event : {}", payload.getEvent());
        switch (payload.getEvent()) {
            case "participantJoined" -> openViduWebhookService.handleParticipantJoin(payload);
            case "sessionDestroyed"  -> openViduWebhookService.handleSessionDestroyed(payload);
            case "participantLeft"   -> openViduWebhookService.handleParticipantLeft(payload);
            default -> {}
        }
        return new BaseResponse<>();
//        return ResponseEntity.ok().build();build
    }
}
