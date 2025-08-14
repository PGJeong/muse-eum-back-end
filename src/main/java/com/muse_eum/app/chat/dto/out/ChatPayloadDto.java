package com.muse_eum.app.chat.dto.out;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 서버가 브로커(개인 큐)로 전달하는 메시지 페이로드
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatPayloadDto {
    private String messageId; // 서버가 생성하는 메시지 식별자(UUID)
    private String recordId; // Redis Streams에서 생성한 Record ID (ACK 처리 위해 필요)
    private String senderUuid; // 발신자 UUID

    private String receiverUuid; // 수신자 UUID
    private String type; // 메시지 타입 (TEXT, IMAGE)
    private String body; // 메시지 본문

    private long sentAt; // 전송 시각 (epoch milliseconds)
}
