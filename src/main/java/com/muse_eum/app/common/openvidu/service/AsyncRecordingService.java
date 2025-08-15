package com.muse_eum.app.common.openvidu.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.muse_eum.app.common.openvidu.OpenViduClient;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.common.redis.service.VideoSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class AsyncRecordingService {

    private final OpenViduClient openViduClient;
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final VideoSessionService videoSessionService;

    @Async
    public void stopVideoRecording(String sessionId, String connectionId, String recordingId) {
        try {
            openViduClient.stopRecording(recordingId)
                    .doOnSuccess(recording -> {
                        log.info("[RECORDING-ASYNC] 녹화 중지 성공: recordingId={}", recording.getId());

                        videoSessionService.getVideoSession(sessionId).ifPresent(session -> {
                            String artistUuid = session.getArtistUuid();
                            if (artistUuid == null) {
                                log.error("[RECORDING-ASYNC] artistUuid 조회 실패: sessionId={}", sessionId);
                                return;
                            }

                            Long eventId = session.getEventId();
                            String fanUuid = getFanUuidFromConnectionId(eventId, connectionId);
                            if (eventId == null || fanUuid == null) {
                                log.error("[RECORDING-ASYNC] eventId 또는 fanUuid 조회 실패: eventId={}, fanUuid={}", eventId, fanUuid);
                                return;
                            }

                            String fanRecordingsKey = RedisKeyGenerator.generateVideoRecordingListKey(eventId, fanUuid);
                            String recordInfo = createRecordInfoJson(recording.getId(), artistUuid);
                            stringRedisTemplate.opsForList().rightPush(fanRecordingsKey, recordInfo);
                            log.info("[RECORDING-ASYNC] 팬 녹화 리스트에 추가: key={}, value={}", fanRecordingsKey, recordInfo);

                            stringRedisTemplate.delete("recording:conn:" + connectionId);
                        });
                    })
                    .doOnError(error -> log.error("[RECORDING-ASYNC] 녹화 중지 실패: recordingId={}, error={}", recordingId, error.getMessage()))
                    .block(); // Async 메소드 내에서는 block()을 사용해 끝까지 실행되도록 보장
        } catch (Exception ex) {
            log.error("[RECORDING-ASYNC] 녹화 중지 예외: recordingId={}, error={}", recordingId, ex.getMessage());
        }
    }

    private String getFanUuidFromConnectionId(Long eventId, String connectionId) {
        if (eventId == null) return null;
        Object fanObj = stringRedisTemplate.opsForHash().get("event:" + eventId + ":conn2fan", connectionId);
        return fanObj != null ? fanObj.toString() : null;
    }

    private String createRecordInfoJson(String recordingId, String artistUuid) {
        try {
            Map<String, String> map = new HashMap<>();
            map.put("recordingId", recordingId);
            map.put("artistUuid", artistUuid);
            return objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            log.error("[RECORDING-ASYNC] JSON 직렬화 실패", e);
            throw new RuntimeException(e);
        }
    }
}
