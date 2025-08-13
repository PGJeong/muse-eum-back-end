package com.muse_eum.app.stt.dto;

import java.util.List;
import lombok.Data;

@Data
public class ConversationLog {
    private List<ConversationMessage> conversationLog;
}
