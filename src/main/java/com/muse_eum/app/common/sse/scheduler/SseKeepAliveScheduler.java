package com.muse_eum.app.common.sse.scheduler;

import com.muse_eum.app.common.sse.repository.EmitterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class SseKeepAliveScheduler {
    private final EmitterRepository emitterRepository;

    // 45초마다 ping 전달
    @Scheduled(fixedRate = 45_000)
    public void sendKeepAlive() {
        emitterRepository.forEach((id, emitter) -> sendPing(id, emitter));
    }

    private void sendPing(String id, SseEmitter emitter) {
        try {
            emitter.send(SseEmitter.event().comment("keep-alive"));
        } catch (IOException ex) {
            log.warn("SSE keep-alive 실패 → emitter 제거: {}", id);
            emitter.completeWithError(ex);
            emitterRepository.deleteById(id);
        }
    }
}
