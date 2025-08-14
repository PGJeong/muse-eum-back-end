package com.muse_eum.app.common.sse.service;

import com.muse_eum.app.common.enums.SseEventType;
import com.muse_eum.app.common.enums.UserType;
import com.muse_eum.app.common.sse.dto.EmitterWrapper;
import com.muse_eum.app.common.sse.dto.EventPayload;
import com.muse_eum.app.common.sse.dto.TranscriptPayload;
import com.muse_eum.app.common.sse.repository.EmitterRepository;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class SseEmitterServiceImpl implements SseEmitterService{

    private final EmitterRepository emitterRepository;

//    private static final Long DEFAULT_TIMEOUT = 60L * 1000 * 60 * 3; // 3시간

    @Override
    public SseEmitter subscribe(Long eventId, String userUuid, UserType userType, HttpServletResponse response) {
        String id = generateSseEmitterId(eventId, userUuid);
        log.info("=== SSE 구독 시작 ===");
        log.info("eventId: {}, userUuid: {}, generatedId: {}", eventId, userUuid, id);

        // 압축 방지 헤더 추가
//        response.setHeader("Cache-Control", "no-cache");
        // response.setHeader("Connection", "keep-alive"); // HTTP/2에서는 금지됨
        response.setHeader("Content-Encoding", "identity"); // 압축 방지
        response.setHeader("X-Accel-Buffering", "no"); // nginx 버퍼링 방지
        response.setHeader("Cache-Control", "no-cache, no-transform");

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
//        SseEmitter emitter = new SseEmitter(6L);
        SseEmitter emitter = new SseEmitter(TimeUnit.HOURS.toMillis(6));
        emitterRepository.save(id, emitter, userType);

        // 나머지 코드는 그대로...
        emitter.onCompletion(() -> {
            log.info("🔴 SSE 연결 완료됨: {}", id);
            emitterRepository.deleteById(id);
        });

        emitter.onTimeout(() -> {
            log.warn("🔴 SSE 연결 타임아웃: {}", id);
            emitterRepository.deleteById(id);
        });

        emitter.onError(throwable -> {
            log.error("🔴 SSE 연결 에러 발생: {}, 에러: {}", id, throwable.getMessage());
            emitterRepository.deleteById(id);
        });

        try {
            emitter.send(SseEmitter.event().name("init").data("ok").reconnectTime(3000)); // 가볍게 먼저 한번 전송 (브라우저에는 안 잡힘)
            sendToClient(id, "subscribe event, id : " + id, "SSE connected");
            log.info("✅ SSE 구독 완료");
        } catch (Exception e) {
            log.error("❌ 초기 메시지 전송 실패: {}", e.getMessage());
            emitterRepository.deleteById(id);
            try {
                throw e;
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        }

        log.info("SSE 연결 생성 완료: {}", id);
        return emitter;
    }

    @Override
    public void sendEventEnd(Long eventId, String fanUuid) {
        String id = generateSseEmitterId(eventId, fanUuid);
        log.info("eventId: {}, fanUuid: {}, generatedId: {}", eventId, fanUuid, id);
        log.info("현재 저장된 emitter 수: {}", emitterRepository.getAllEmitterCount()); // 이 메서드 추가 필요


        EmitterWrapper wrapper = emitterRepository.findById(id);
        log.info("wrapper 존재: {}", wrapper != null);

        if (wrapper != null) {
            log.info("wrapper userType: {}", wrapper.getUserType());

            // 🔥 emitter 상태 체크
            try {
                wrapper.getEmitter().send(SseEmitter.event()
                        .name("test")
                        .data("connection_test"));
                log.info("emitter 상태 정상 - 테스트 메시지 전송 성공");
            } catch (Exception e) {
                log.error("emitter 상태 이상 - 테스트 메시지 전송 실패: {}", e.getMessage());
                emitterRepository.deleteById(id);
                return;
            }

            if (wrapper.getUserType() == UserType.FAN) {
                EventPayload payload = EventPayload.builder()
                        .type(SseEventType.CALL_END)
                        .build();

                try {
                    sendToClient(id, SseEventType.CALL_END.name(), payload);
                    log.info("✅ 이벤트 종료 전송!");
                } catch (Exception e) {
                    log.error("❌ 이벤트 종료 실패: {}", e.getMessage());
                    emitterRepository.deleteById(id);
                }
            } else {
                log.debug("FAN 타입이 아니라서 전송 안 함");
            }
        } else {
            log.error("❌ wrapper가 null - emitter가 존재하지 않음");
        }
        log.info("=== 토큰 전송 종료 ===");
    }

    @Override
    public void sendNextArtistToken(Long eventId, String fanUuid,String token) {
        String id = generateSseEmitterId(eventId, fanUuid);
        log.info("=== 토큰 전송 시작 ===");
        log.info("eventId: {}, fanUuid: {}, generatedId: {}", eventId, fanUuid, id);
        log.info("현재 저장된 emitter 수: {}", emitterRepository.getAllEmitterCount()); // 이 메서드 추가 필요


        EmitterWrapper wrapper = emitterRepository.findById(id);
        log.info("wrapper 존재: {}", wrapper != null);

        if (wrapper != null) {
            log.info("wrapper userType: {}", wrapper.getUserType());

            // 🔥 emitter 상태 체크
            try {
                wrapper.getEmitter().send(SseEmitter.event()
                        .name("test")
                        .data("connection_test"));
                log.info("emitter 상태 정상 - 테스트 메시지 전송 성공");
            } catch (Exception e) {
                log.error("emitter 상태 이상 - 테스트 메시지 전송 실패: {}", e.getMessage());
                emitterRepository.deleteById(id);
                return;
            }

            if (wrapper.getUserType() == UserType.FAN) {
                EventPayload payload = EventPayload.builder()
                        .type(SseEventType.NEXT_ARTIST_TOKEN)
                        .data(token)
                        .build();

                try {
                    sendToClient(id, "NEXT_ARTIST_TOKEN", payload);
                    log.info("✅ 토큰 전송 성공!");
                } catch (Exception e) {
                    log.error("❌ 토큰 전송 실패: {}", e.getMessage());
                    emitterRepository.deleteById(id);
                }
            } else {
                log.debug("FAN 타입이 아니라서 전송 안 함");
            }
        } else {
            log.error("❌ wrapper가 null - emitter가 존재하지 않음");

            // 🔥 모든 저장된 emitter ID 출력
            emitterRepository.logAllEmitterIds(); // 이 메서드도 추가 필요
        }
        log.info("=== 토큰 전송 종료 ===");
    }

    @Override
    public void sendTranscriptToUser(Long eventId, String receiverUuid, String message) {
        String id = generateSseEmitterId(eventId, receiverUuid);
        TranscriptPayload payload = TranscriptPayload.builder()
                .type(SseEventType.TRANSCRIPT)
                .targetUuid(receiverUuid)
                .subtitle(message)
                .build();
        try {
            sendToClient(id, "TRANSCRIPT", payload);
        } catch (Exception e) {
            log.warn("[SSE] 자막 전송 실패");
        }
    }

    @Override
    public void sendArtistEventEnd(Long eventId, String artistUuid) {
        String id = generateSseEmitterId(eventId, artistUuid);
        log.info("=== 아티스트 이벤트 종료 전송 시작 ===");
        log.info("eventId: {}, artistUuid: {}, generatedId: {}", eventId, artistUuid, id);

        EmitterWrapper wrapper = emitterRepository.findById(id);
        if (wrapper != null) {
            if (wrapper.getUserType() == UserType.ARTIST) {
                EventPayload payload = EventPayload.builder()
                        .type(SseEventType.EVENT_END)
                        .build();

                try {
                    sendToClient(id, SseEventType.EVENT_END.name(), payload);
                    log.info("✅ 아티스트에게 이벤트 종료 전송 성공!");
                } catch (Exception e) {
                    log.error("❌ 아티스트에게 이벤트 종료 전송 실패: {}", e.getMessage());
                    emitterRepository.deleteById(id);
                }
            } else {
                log.warn("요청된 UUID는 아티스트가 아닙니다: {}", artistUuid);
            }
        } else {
            log.error("❌ wrapper가 null - emitter가 존재하지 않음: {}", id);
        }
        log.info("=== 아티스트 이벤트 종료 전송 종료 ===");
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
