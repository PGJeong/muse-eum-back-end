package com.muse_eum.app.common.sse.service;

import com.muse_eum.app.common.enums.SseEventType;
import com.muse_eum.app.common.enums.UserType;
import com.muse_eum.app.common.sse.dto.EmitterWrapper;
import com.muse_eum.app.common.sse.dto.EventPayload;
import com.muse_eum.app.common.sse.repository.EmitterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

@Service
@RequiredArgsConstructor
@Slf4j
public class SseEmitterServiceImpl implements SseEmitterService{

    private final EmitterRepository emitterRepository;

    private static final Long DEFAULT_TIMEOUT = 60L * 1000 * 60 * 3; // 3시간

    @Override
    public SseEmitter subscribe(Long eventId, String userUuid, UserType userType) {
        String id = generateSseEmitterId(eventId, userUuid);
        // 기존에 연결된 sse-emitter가 있다면 삭제
        EmitterWrapper old = emitterRepository.findById(id);
        if (old != null) {
            try {
                old.getEmitter().complete();
            } catch (Exception e) {
                log.warn("기존 emitter 정리 중 오류: {}", e.getMessage());
            }
            emitterRepository.deleteById(id);
        }

        // 새로운 sseEmitter 생성 / 레포지토리에 저장
        SseEmitter emitter = new SseEmitter(DEFAULT_TIMEOUT);
        emitterRepository.save(id, emitter, userType);

        // sseEmitter의 완료(onCompletion) 및 타이움아웃(Timeout)시 해당 emitter를 삭제하는 콜백
//        emitter.onCompletion(() -> emitterRepository.deleteById(id));
//        emitter.onTimeout(() -> emitterRepository.deleteById(id));


        emitter.onCompletion(() -> {
            log.info("SSE 연결 완료됨: {}", id);
            emitterRepository.deleteById(id);
        });

        emitter.onTimeout(() -> {
            log.warn("SSE 연결 타임아웃: {}", id);
            emitterRepository.deleteById(id);
        });

        // 에러 콜백 추가
        emitter.onError(throwable -> {
            log.error("SSE 연결 에러 발생: {}, 에러: {}", id, throwable.getMessage());
            emitterRepository.deleteById(id);
        });

        try {
            // 클라이언트에게 구독 이벤트 전송
            sendToClient(id, "subscribe event, id : " + id, "SSE connected");
        } catch (Exception e) {
            emitterRepository.deleteById(id);
            throw e;
        }
        log.info("SSE 연결 생성 완료: {}", id);
        return emitter;
    }

    @Override
    public void sendNextArtistToken(Long eventId, String fanUuid,String token) {
        String id = generateSseEmitterId(eventId, fanUuid);
        EmitterWrapper wrapper = emitterRepository.findById(id);
        if(wrapper != null && wrapper.getUserType() == UserType.FAN) {
            EventPayload payload = EventPayload.builder()
                    .type(SseEventType.NEXT_ARTIST_TOKEN)
                    .data(token)
                    .build();
            try {
                sendToClient(id, "NEXT_ARTIST_TOKEN", payload);
                log.info("[SSE_Emitter_Service : SendNextArtistToken] sse 팬에게 다음 아티스트 세션 토큰 전달 완료~ data: {}", payload.getData());

            } catch (Exception e) {
                log.warn("[SSE_Emitter_Service : SendNextArtistToken]SSE first send failed: {}", e.getMessage());
                emitterRepository.deleteById(id);
            }
        } else {
            log.debug("[SSE_Emitter_Service : SendNextArtistToken]FAN 타입이 아니라서 전송 안 함: {}", id);
        }
    }
    /**
     * sseEmitter를 통해 클라이언트에게 이벤트 전송
     * @param id
     * @param data
     */
    private void sendToClient(String id, String sseEventName, Object data) {
        EmitterWrapper sseEmitter = emitterRepository.findById(id);
        if (sseEmitter == null) {
            log.error("\uD83D\uDD25 \uD83D\uDD25 Emitter not found for id: {}", id);
            throw new RuntimeException("Emitter not found");
        }
        try {
            sseEmitter.getEmitter().send(
                    SseEmitter.event()
                            .id(id) // 이벤트 ID
                            .name(sseEventName) // 이벤트 이름
                            .data(data) // 전송할 데이터
            );
            log.info("전달, 전달");
        } catch (IOException ex) {
            // 전송 중 오류 발생 시 emitter 완료, 레포지토리에서 삭제
            sseEmitter.getEmitter().completeWithError(ex);
            emitterRepository.deleteById(id);
            throw new RuntimeException("연결 오류 발생");
        }
    }

    private String generateSseEmitterId(Long eventId, String userUuid) {
        return eventId + ":" + userUuid;
    }
}
