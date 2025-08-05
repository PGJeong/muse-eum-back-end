package com.muse_eum.app.common.sse.service;

import com.muse_eum.app.common.WebClient.openvidu.dto.ConnectionObjectDto;
import com.muse_eum.app.common.enums.SseEventType;
import com.muse_eum.app.common.sse.dto.EventPayload;
import com.muse_eum.app.common.sse.dto.EventType;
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
    public SseEmitter subscribe(Long eventId, String userUuid) {
        String id = generateSseEmitterId(eventId, userUuid);
        // 기존에 연결된 sse-emitter가 있다면 삭제
        SseEmitter old = emitterRepository.findById(id);
        if (old != null) {
            old.complete();                 // 스트림 닫기
            emitterRepository.deleteById(id);
        }

        // 새로운 sseEmitter 생성 / 레포지토리에 저장
        SseEmitter sseEmitter = emitterRepository.save(id, new SseEmitter(DEFAULT_TIMEOUT));

        // sseEmitter의 완료(onCompletion) 및 타이움아웃(Timeout)시 해당 emitter를 삭제하는 콜백
        sseEmitter.onCompletion(() -> emitterRepository.deleteById(id));
        sseEmitter.onTimeout(() -> emitterRepository.deleteById(id));

        // 클라이언트에게 구독 이벤트 전송
        sendToClient(id, "subscribe event, id : " + id, "SSE connected");

        return sseEmitter;
    }

    @Override
    public void sendNextArtistToken(Long eventId, String fanUuid, ConnectionObjectDto dto) {
        String id = generateSseEmitterId(eventId, fanUuid);
        EventPayload payload = EventPayload.builder()
                .type(SseEventType.NEXT_ARTIST_TOKEN)
                .data(dto)
                .build();
        sendToClient(id, payload.getType().name(), payload);
    }

//    public void broadcast(String userUuid, EventPayload eventPayload) {
//        sendToClient(userUuid, eventPayload);
//    }

    /**
     * sseEmitter를 통해 클라이언트에게 이벤트 전송
     * @param id
     * @param data
     */
    private void sendToClient(String id, String sseEventName, Object data) {
        SseEmitter sseEmitter = emitterRepository.findById(id);
        try {
            sseEmitter.send(
                    SseEmitter.event()
                            .id(id) // 이벤트 ID
                            .name(sseEventName) // 이벤트 이름
                            .data(data) // 전송할 데이터
            );
        } catch (IOException ex) {
            // 전송 중 오류 발생 시 emitter 완료, 레포지토리에서 삭제
            sseEmitter.completeWithError(ex);
            emitterRepository.deleteById(id);
            throw new RuntimeException("연결 오류 발생");
        }
    }

    private String generateSseEmitterId(Long eventId, String userUuid) {
        return eventId + ":" + userUuid;
    }
}
