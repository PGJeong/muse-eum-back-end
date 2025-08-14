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

                openViduClient.getRecording(recordingId)
                        .publishOn(Schedulers.boundedElastic()) // I/O 작업을 별도 스레드에서 처리
                        .doOnSuccess(recording -> {
                            if ("ready".equals(recording.getStatus())) {
                                log.info("[REC-PROCESS] 녹화 파일 처리 시작: recordingId={}", recordingId);
                                photobookMediaService.createRecordingVideoFromServer(
                                        fanUuid,
                                        eventId,
                                        artistUuid,
                                        recording.getUrl(),
                                        recording.getDuration(),
                                        recording.getSize()
                                );
                            } else {
                                log.warn("[REC-PROCESS] 녹화 파일이 아직 준비되지 않음: recordingId={}, status={}", recordingId, recording.getStatus());
                                // TODO: 재처리 로직을 위해 실패 목록을 다른 곳에 저장할 수 있음
                            }
                        })
                        .doOnError(error -> log.error("[REC-PROCESS] 녹화 정보 조회 실패: recordingId={}", recordingId, error))
                        .subscribe();

            } catch (Exception e) {
                log.error("[REC-PROCESS] 녹화 정보 처리 중 오류 발생: infoJson={}", infoJson, e);
            }
        }

        // 처리 완료 후 Redis 키 삭제
        stringRedisTemplate.delete(key);
        log.info("[REC-PROCESS] 팬 녹화 후처리 완료 및 Redis 키 삭제: key={}", key);
    }
}
