package com.muse_eum.app.common.scheduler;

import com.muse_eum.app.common.sse.dto.EmitterWrapper;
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

    // 15초마다 ping 전달
    @Scheduled(fixedRate = 15_000)
    public void sendKeepAlive() {
        emitterRepository.forEach(this::sendPing);
    }

    private void sendPing(String id, EmitterWrapper emitter) {
        try {
//            emitter.getEmitter().send(SseEmitter.event().comment("keep-alive"));
            emitter.getEmitter().send(SseEmitter.event().name("ping").data("{}"));
        } catch (IOException ex) {
            log.warn("keep-alive fail → {} : {} ({})", id, ex.getClass().getSimpleName(), ex.getMessage());
            emitter.getEmitter().completeWithError(ex);
            emitterRepository.deleteById(id);
        }
    }
}
