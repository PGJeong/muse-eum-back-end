package com.muse_eum.app.chat.dto.in;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ChatAckRequestDto {
    @NotBlank
    private String recordId; // Redis Streams에서 생성한 Record ID
}
