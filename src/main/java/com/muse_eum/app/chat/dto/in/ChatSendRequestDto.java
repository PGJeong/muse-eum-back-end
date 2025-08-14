package com.muse_eum.app.chat.dto.in;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 클라이언트가 STOMP로 전송하는 1:1 채팅 요청 DTO
// 추후 Controller에서 messageId, senderUuid, sentAt 추가하여 ChatMessagePayloadDto 생성 후 브로커로 전달
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatSendRequestDto {
    @NotBlank
    private String receiverUuid; // 수신자 UUID

    @NotBlank
    private String type; // 메시지 타입 (TEXT, IMAGE)

    @NotBlank
    @Size(max = 2000)
    private String body; // 메시지 본문
}
