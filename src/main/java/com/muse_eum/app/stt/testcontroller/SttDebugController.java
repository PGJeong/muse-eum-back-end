package com.muse_eum.app.stt.testcontroller;

import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.common.redis.RedisHandler;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.stt.service.ConversationRecordService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1/events/debug/stt")
@RequiredArgsConstructor
public class SttDebugController {

    private final ConversationRecordService conversationRecordService;
    private final RedisHandler redisHandler;

    // 1) Redis 안에 뭐 있는지 빠르게 확인
    @GetMapping("/peek")
    public Map<String, Object> peek(
            @RequestParam Long eventId,
            @RequestParam String artistUuid,
            @RequestParam String fanUuid
    ) {
        String key = RedisKeyGenerator.generateSttKey(eventId, artistUuid, fanUuid);
        var list = redisHandler.getList(key);
        int size = (list == null) ? 0 : list.size();
        // 앞 3개만 미리보기
        var preview = (list == null) ? List.of() : list.stream().limit(3).toList();
        return Map.of(
                "key", key,
                "size", size,
                "preview", preview
        );
    }

    // 2) Redis -> DB 저장 트리거
    @PostMapping("/persist")
    public Map<String, Object> persist(
            @RequestParam Long eventId,
            @RequestParam String artistUuid,
            @RequestParam String fanUuid
    ) {
        Long id = conversationRecordService.createConversationRecord(eventId, artistUuid, fanUuid);
        return Map.of("savedId", id);
    }

    /** 예: GET /dev/summary/123?temperature=0.3 */
    @GetMapping("/{conversationRecordId}")
    public BaseResponse<Void> summarize(
            @PathVariable Long conversationRecordId,
            @RequestParam(defaultValue = "0.3") Double temperature
    ) {
        // 내부에서 DB -> JSON 파싱 -> OpenAI 호출 -> summary 저장까지 하도록 해도 되고,
        // 필요한 경우 반환만 하고 저장은 별도 처리해도 됨
        conversationRecordService.createConversationRecordSummary(conversationRecordId);
        return new BaseResponse<>();
    }
}