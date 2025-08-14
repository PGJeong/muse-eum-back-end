package com.muse_eum.app.chat.controller;

import com.muse_eum.app.chat.dto.in.ChatAckRequestDto;
import com.muse_eum.app.chat.dto.in.ChatSendRequestDto;
import com.muse_eum.app.chat.dto.out.ChatPayloadDto;
import com.muse_eum.app.chat.infra.RedisStreamsService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.RecordId;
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

        // redis streams: 인박스와 컨슈머 그룹이 없다면 만들기
        // 보통 구독 시작 시 호출하지만, 여러 차례 적용해도 영향이 없으므로 호출함 (멱등)
        try {
            redisStreamsService.ensureGroup(receiverUuid);
        } catch (Exception e) {
            log.warn("ensureGroup(receiver) failed: {}", e.getMessage());
        }

        // redis streams: 인박스에 XADD
        String recordId = null;

        try {
            RecordId rid = redisStreamsService.xaddToInbox(
                    messageId,
                    senderUuid,
                    receiverUuid,
                    type,
                    body,
                    sentAt
            );

            recordId = (rid != null) ? rid.getValue() : null;
        } catch (Exception e) {
            log.error("XADD failed: receiver={}, msgId={}, err={}", receiverUuid, messageId, e.getMessage(), e);
        }

        // 브로커로 내보낼 페이로드 구성
        ChatPayloadDto payload = ChatPayloadDto.builder()
                .messageId(messageId)
                .recordId(recordId)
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

        if (log.isDebugEnabled()) {
            log.debug("chat.send -> messageId={}, sender={}, receiver={}, type={}, body={}",
                    messageId, senderUuid, receiverUuid, req.getType(),
                    req.getBody());
        }
    }

    // 클라이언트 전송: SEND destination:/pub/chat.ack 본문(JSON): { "streamId": "1723789012345-0" }
    @MessageMapping("/chat.ack")
    public void ack(@Valid ChatAckRequestDto req, Principal principal) {
        String userUuid = principal.getName(); // JwtPrincipalHandshakeHandler에서 세팅한 uuid
        String recordId = req.getRecordId(); // Redis Streams에서 생성한 Record ID

        try {
            RecordId rid = RecordId.of(recordId);
            Long acked = redisStreamsService.ackInbox(userUuid, rid);

            if (acked != null && acked > 0L) {
                if (log.isDebugEnabled()) {
                    log.debug("ACK ok: user={}, streamId={}", userUuid, recordId);
                }
            } else {
                // 이미 ACK 되었거나(중복), 존재하지 않는 ID일 수 있음
                log.info("ACK no-op: user={}, streamId={}", userUuid, recordId);
            }
        } catch (IllegalArgumentException e) {
            // 잘못된 형식의 streamId
            log.warn("ACK invalid streamId format: user={}, streamId={}, err={}", userUuid, recordId, e.getMessage());
        } catch (Exception e) {
            // Redis 일시 오류 등
            log.error("ACK failed: user={}, streamId={}, err={}", userUuid, recordId, e.getMessage(), e);
        }
    }
}
