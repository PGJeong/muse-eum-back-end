package com.muse_eum.app.common.redis.service;

import com.muse_eum.app.common.redis.dto.ChatSessionDto;

import java.util.*;

public interface ChatSessionService {
    void updateChatSession(Long eventId, Long roomId, ChatSessionDto chatSessionDto);

    Map<Object, Object> getChatSession(Long eventId, Long roomId);

    /**
     * 특정 채팅 세션의 상태를 업데이트합니다.
     *
     * @param newStatus 새로운 상태 ("active", "ended")
     */
    void updateChatSessionStatus(Long eventId, Long roomId, String newStatus);

    /**
     * 특정 채팅 세션 정보를 삭제합니다.
     *
     * @return 삭제 성공 시 - true / 실패 시 - false
     */
    Boolean deleteChatSession(Long eventId, Long roomId);
}
