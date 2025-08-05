package com.muse_eum.app.common.sse.service;

import com.muse_eum.app.common.sse.repository.EmitterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class SseEmitterServiceImpl implements SseEmitterService{

    private final EmitterRepository emitterRepository;

    private static final Long DEFAULT_TIMEOUT = 60L * 1000 * 60;

    @Override
    public SseEmitter subscribe(String userUuid) {
        // 기존에 연결된 sse-emitter가 있다면 삭제
        SseEmitter old = emitterRepository.findById(userUuid);
        if (old != null) {
            old.complete();                 // 스트림 닫기
            emitterRepository.deleteById(userUuid);
        }

        // 새로운 sseEmitter 생성 / 레포지토리에 저장
        SseEmitter sseEmitter = emitterRepository.save(userUuid, new SseEmitter(DEFAULT_TIMEOUT));

        // sseEmitter의 완료(onCompletion) 및 타이움아웃(Timeout)시 해당 emitter를 삭제하는 콜백
        sseEmitter.onCompletion(() -> emitterRepository.deleteById(userUuid));
        sseEmitter.onTimeout(() -> emitterRepository.deleteById(userUuid));

        // 클라이언트에게 구독 이벤트 전송
        sendToClient(userUuid, "subscribe event, userUuid : " + userUuid);

        return sseEmitter;
    }

//    public void broadcast(String userUuid, EventPayload eventPayload) {
//        sendToClient(userUuid, eventPayload);
//    }

    /**
     * sseEmitter를 통해 클라이언트에게 이벤트 전송
     * @param userUuid
     * @param data
     */
    private void sendToClient(String userUuid, Object data) {
        SseEmitter sseEmitter = emitterRepository.findById(userUuid);
        try {
            sseEmitter.send(
                    SseEmitter.event()
                            .id(userUuid) // 이벤트 ID
                            .name("SUBSCRIBE") // 이벤트 이름
                            .data("SSE connected") // 전송할 데이터
            );
        } catch (IOException ex) {
            // 전송 중 오류 발생 시 emitter 완료, 레포지토리에서 삭제
            sseEmitter.completeWithError(ex);
            emitterRepository.deleteById(userUuid);
            throw new RuntimeException("연결 오류 발생");
        }
    }
}
