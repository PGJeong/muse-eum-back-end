package com.muse_eum.app.stt.service;

import com.muse_eum.app.common.redis.RedisHandler;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.stt.dto.SessionRequestDto;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SessionFinalizeService {
    private final RedisHandler redisHandler;
    private final ConversationRecordService conversationRecordService;

    public List<Long> finalizeSession(List<SessionRequestDto> dtos) {
        List<Long> saveIds = new ArrayList<>();
        for (SessionRequestDto dto : dtos) {
            Long id = conversationRecordService.createConversationRecord(
                    dto.getEventId(), dto.getArtistUuid(), dto.getFanUuid());
            saveIds.add(id);
        }
        return saveIds;
    }
}
