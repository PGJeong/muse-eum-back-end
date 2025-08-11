package com.muse_eum.app.chat.controller;

import com.muse_eum.app.chat.dto.ChatPayloadDto;
import com.muse_eum.app.chat.dto.ChatSendRequestDto;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Slf4j
@Controller
@RequiredArgsConstructor
public class ChatController {

    private final SimpMessagingTemplate messagingTemplate;

    // 클라이언트 전송: SEND destination:/pub/chat.send 본문(JSON): { "receiverUuid":"상대-UUID", "type":"TEXT", "body":"안녕하세요" }
    @MessageMapping("/chat.send")
    public void send(@Valid ChatSendRequestDto req, Principal principal) {
        String messageId = UUID.randomUUID().toString();
        String senderUuid = principal.getName(); // JwtPrincipalHandshakeHandler에서 세팅한 uuid
        String receiverUuid = req.getReceiverUuid();
        String type = req.getType();
        String body = req.getBody();
        long sentAt = System.currentTimeMillis();

        // 브로커로 내보낼 페이로드 구성
        ChatPayloadDto payload = ChatPayloadDto.builder()
                .messageId(messageId)
                .senderUuid(senderUuid)
                .receiverUuid(receiverUuid)
                .type(type)
                .body(body)
                .sentAt(sentAt)
                .build();

        // 수신자 개인 큐로 전송
        messagingTemplate.convertAndSendToUser(receiverUuid, "/queue/chat", payload);

        // 자신에게도 에코 전송 (클라이언트 UI 동기화/ACK 용도)
        messagingTemplate.convertAndSendToUser(senderUuid, "/queue/chat", payload);

        if (log.isDebugEnabled()) {
            log.debug("chat.send -> messageId={}, sender={}, receiver={}, type={}, body={}",
                    messageId, senderUuid, receiverUuid, req.getType(),
                    req.getBody());
        }
    }
}
