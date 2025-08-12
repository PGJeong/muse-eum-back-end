package com.muse_eum.app.stt.dto;

import com.muse_eum.app.common.domain.ConversationRecord;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ConversationMessage {
    private String message;
    private String speaker;

}
