package com.muse_eum.app.chat.config;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Slf4j
@Configuration
@EnableScheduling // 애플리케이션 컨텍스트에 이 빈이 등록되면 @Scheduled 메서드가 자동 실행
@RequiredArgsConstructor
public class InboxTrimScheduler {
    private static final String INBOX_PATTERN = "chat:inbox:*";

    private final StringRedisTemplate redis;

    @Value("${chat.streams.retention-days}")
    private int retentionDays; // 채팅 보존일수

    // Redis Streams 인박스(chat:inbox:*)를 주기적으로 정리(XTRIM)
    // 주기적으로 모든 인박스 스트림에 대해 "XTRIM key MINID ~ <thresholdId>" 수행
    @Scheduled(
            fixedDelayString = "${chat.streams.trim-interval-ms}", // 스케줄 주기
            initialDelayString = "${chat.streams.trim-initial-delay-ms}" // 앱 기동 직후 약간 여유를 둔 뒤 첫 실행
    )
    public void trimAllInboxes() {
        final long nowMs = System.currentTimeMillis();
        final long retentionMs = Duration.ofDays(Math.max(1, retentionDays)).toMillis();
        final long thresholdMs = nowMs - retentionMs;
        final String thresholdId = thresholdMs + "-0"; // MINID 기준 ID

        int scanned = 0;
        int trimmed = 0;

        // Redis에 저장된 채팅방 키(chat:inbox:유저ID)를 하나씩 찾기
        // SCAN 명령어는 한 번에 다 가져오지 않고, 조금씩 가져옴
        final ScanOptions scan = ScanOptions.scanOptions()
                .match(INBOX_PATTERN)
                .count(500) // 힌트 값 (한 번에 얼마나 가져오고 싶은지, 보장 X)
                .build();

        try (RedisConnection conn = redis.getConnectionFactory().getConnection();
             Cursor<byte[]> cursor = conn.scan(scan)) {

            // 각 Stream에 XTRIM 실행
            // MAXLEN: 개수 기준으로 잘라냄
            // MINID: 시간 기준으로 잘라냄
            while (cursor.hasNext()) {
                byte[] keyBytes = cursor.next();
                scanned++;

                // XTRIM key MINID ~ thresholdId
                try {
                    Object res = conn.execute(
                            "XTRIM",
                            keyBytes,
                            "MINID".getBytes(StandardCharsets.UTF_8), // 특정 시간 이전의 모든 메시지 삭제 ("3일 전 타임스탬프-0")
                            "~".getBytes(StandardCharsets.UTF_8), // 근사 트림 옵션, 내부 구현상 조금 느슨하게 잘라 성능/락 경쟁 완화
                            thresholdId.getBytes(StandardCharsets.UTF_8)
                    );
                    trimmed++;
                } catch (Exception e) {
                    // Redis 6.x 등 MINID 미지원일 수 있음
                    log.warn("XTRIM MINID failed for key={}, thresholdId={}, err={}",
                            new String(keyBytes, StandardCharsets.UTF_8), thresholdId, e.getMessage());
                }
            }
        } catch (Exception scanErr) {
            log.error("SCAN {} failed: {}", INBOX_PATTERN, scanErr.getMessage(), scanErr);
        }

        if (log.isInfoEnabled()) {
            log.info("Trim finished: scannedKeys={}, trimmedKeys={}, thresholdId={}",
                    scanned, trimmed, thresholdId);
        }
    }
}
