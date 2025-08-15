package com.muse_eum.app.room.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.muse_eum.app.common.openvidu.OpenViduClient;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.photobook.service.PhotobookMediaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecordingProcessingServiceImpl implements RecordingProcessingService {

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final OpenViduClient openViduClient;
    private final PhotobookMediaService photobookMediaService;

    @Async("taskExecutor")
    @Override
    public void processFanRecordings(String fanUuid, Long eventId) {
        log.info("[REC-PROCESS] 팬 녹화 후처리 시작: fanUuid={}, eventId={}", fanUuid, eventId);
        String key = RedisKeyGenerator.generateFanRecordingsKey(eventId, fanUuid);

        List<String> recordingInfoList = stringRedisTemplate.opsForList().range(key, 0, -1);

        if (recordingInfoList == null || recordingInfoList.isEmpty()) {
            log.info("[REC-PROCESS] 처리할 녹화 목록이 없습니다: key={}", key);
            return;
        }

        for (String infoJson : recordingInfoList) {
            try {
                Map<String, String> infoMap = objectMapper.readValue(infoJson, new TypeReference<>() {});
                String recordingId = infoMap.get("recordingId");
                String artistUuid = infoMap.get("artistUuid");

                // Poll for "ready" status with a timeout
                boolean processed = false;
                for (int i = 0; i < 12; i++) { // Poll for up to 60 seconds
                    com.muse_eum.app.common.openvidu.dto.RecordingResponseDto recording = openViduClient.getRecording(recordingId).block(); // Block to get result
                    if (recording != null && "ready".equals(recording.getStatus())) {
                        log.info("[REC-PROCESS] 녹화 파일 처리 시작: recordingId={}", recordingId);
                        photobookMediaService.createRecordingVideoFromServer(
                                fanUuid,
                                eventId,
                                artistUuid,
                                recording.getUrl(),
                                recording.getDuration(),
                                recording.getSize()
                        );
                        processed = true;
                        break; // Exit loop on success
                    }
                    log.info("[REC-PROCESS] 녹화 파일 준비 대기 중... recordingId={}, status={}", recordingId, (recording != null ? recording.getStatus() : "null"));
                    Thread.sleep(5000); // Wait 5 seconds before retrying
                }

                if (!processed) {
                    log.warn("[REC-PROCESS] 녹화 파일이 1분 후에도 준비되지 않음: recordingId={}", recordingId);
                }

            } catch (Exception e) {
                log.error("[REC-PROCESS] 녹화 정보 처리 중 오류 발생: infoJson={}", infoJson, e);
                if (e instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        // This now correctly executes after the loop has finished processing all items.
        stringRedisTemplate.delete(key);
        log.info("[REC-PROCESS] 팬 녹화 후처리 완료 및 Redis 키 삭제: key={}", key);
    }
}
