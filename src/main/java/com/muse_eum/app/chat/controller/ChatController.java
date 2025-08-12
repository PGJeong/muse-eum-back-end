package com.muse_eum.app.chat.controller;

import com.muse_eum.app.chat.dto.ChatPayloadDto;
import com.muse_eum.app.chat.dto.ChatSendRequestDto;
import com.muse_eum.app.chat.redis.RedisStreamsService;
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
    private final RedisStreamsService redisStreamsService;

    // 클라이언트 전송: SEND destination:/pub/chat.send 본문(JSON): { "receiverUuid":"상대-UUID", "type":"TEXT", "body":"안녕하세요" }
    @MessageMapping("/chat.send")
    public void send(@Valid ChatSendRequestDto req, Principal principal) {
        // 페이로드 값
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

        // 실시간 전송: 수신자 개인 큐로 전송
        messagingTemplate.convertAndSendToUser(receiverUuid, "/queue/chat", payload);

        // 실시간 전송: 자신에게도 에코 전송 (클라이언트 UI 동기화/ACK 용도)
        messagingTemplate.convertAndSendToUser(senderUuid, "/queue/chat", payload);

        // redis streams: 인박스와 컨슈머 그룹이 없다면 만들기
        // 보통 구독 시작 시 호출하지만, 여러 차례 적용해도 영향이 없으므로 호출함 (멱등)
        try {
            redisStreamsService.ensureGroup(receiverUuid);
        } catch (Exception e) {
            log.warn("ensureGroup(receiver) failed: {}", e.getMessage());
        }

        // redis streams: 인박스에 XADD
        try {
            redisStreamsService.xaddToInbox(
                    messageId,
                    senderUuid,
                    receiverUuid,
                    type,
                    body,
                    sentAt
            );
        } catch (Exception e) {
            log.error("XADD failed: receiver={}, msgId={}, err={}", receiverUuid, messageId, e.getMessage(), e);
        }

        if (log.isDebugEnabled()) {
            log.debug("chat.send -> messageId={}, sender={}, receiver={}, type={}, body={}",
                    messageId, senderUuid, receiverUuid, req.getType(),
                    req.getBody());
        }
    }
}
