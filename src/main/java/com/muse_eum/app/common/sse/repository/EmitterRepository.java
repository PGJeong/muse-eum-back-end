package com.muse_eum.app.common.sse.repository;

import com.muse_eum.app.common.enums.UserType;
import com.muse_eum.app.common.sse.dto.EmitterWrapper;
import org.springframework.stereotype.Repository;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

@Repository
public class EmitterRepository {
    private final Map<String, EmitterWrapper> emitters = new ConcurrentHashMap<>();

    // userId로 해당 클라이언트 SseEmitter 객체 조회
    public EmitterWrapper  findById(String userUuid) {
        return emitters.get(userUuid);
    }

    // 해당 클라이언트를 위한 SseEmitter 생성, Map에 저장
    public SseEmitter save(String userUuid, SseEmitter sseEmitter, UserType userType) {
        emitters.put(userUuid, new EmitterWrapper(sseEmitter, userType));
        return sseEmitter;
    }

    // 클라이언트 SseEmitter 객체를 제거한다.
    public void deleteById(String userUuid) {
        emitters.remove(userUuid);
    }

    public void forEach(BiConsumer<String, EmitterWrapper> action) {
        emitters.forEach(action);   // ConcurrentHashMap의 forEach 그대로 위임
    }
}
