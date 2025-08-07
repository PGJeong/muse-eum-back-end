package com.muse_eum.app.common.WebClient.openvidu.controller;

import com.muse_eum.app.common.WebClient.openvidu.dto.OpenViduWebhookDto;
import com.muse_eum.app.common.WebClient.openvidu.service.OpenViduWebhookService;
import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/webhook/openvidu")
@RequiredArgsConstructor
@Slf4j
public class OpenViduWebhookController {
    private final OpenViduWebhookService openViduWebhookService;

    @Value("${openvidu.secret}")
    private String OPENVIDU_SECRET;

    @PostMapping
    public BaseResponse<Void> receive(@RequestHeader("Authorization") String auth,
                                      @RequestBody OpenViduWebhookDto payload) {

        if (!auth.equals(OPENVIDU_SECRET))
            return new BaseResponse<>(BaseResponseStatus.NO_ACCESS_AUTHORITY);
//            return ResponseEntity.status(401).build();

        switch (payload.getEvent()) {
            case "participantJoined" -> openViduWebhookService.handleParticipantJoin(payload);
//            case "participantLeft"   -> handleLeft(payload, eventId, artistUuid);
//            case "sessionDestroyed"  -> handleSessionDestroyed(eventId, artistUuid);
            default -> {}
        }
        return new BaseResponse<>(BaseResponseStatus.SUCCESS);
//        return ResponseEntity.ok().build();build
    }
}
