package com.muse_eum.app.artist.dto.request;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class TranscriptionRequest {

    private List<ConversationLog> conversationLog;

    @Data
    public static class ConversationLog {
        private String message;
        private Speaker speaker;
        private LocalDateTime timestamp;
    }

    public enum Speaker {
        FAN, ARTIST
    }
}
