package com.muse_eum.app.common.WebClient.openvidu.controller;

import com.muse_eum.app.common.WebClient.openvidu.dto.OpenViduWebhookDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/webhook/openvidu")
@RequiredArgsConstructor
@Slf4j
public class OpenViduWebhookController {

//    @Value("${openvidu.secret}")
//    private String OPENVIDU_SECRET;

    @PostMapping
    public ResponseEntity<Void> receive(
//            @RequestHeader("Authorization") String auth,
                                        @RequestBody OpenViduWebhookDto payload) {

//        if (!auth.equals(OPENVIDU_SECRET)) return ResponseEntity.status(401).build();



        switch (payload.getEvent()) {
//            case "participantJoined" -> handleJoin(payload, eventId, artistUuid);
//            case "participantLeft"   -> handleLeft(payload, eventId, artistUuid);
//            case "sessionDestroyed"  -> handleSessionDestroyed(eventId, artistUuid);
            default -> {}
        }
        return ResponseEntity.ok().build();
    }
}
