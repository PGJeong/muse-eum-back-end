package com.muse_eum.app.auth.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.util.StopWatch;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("rt-mysql") // rt-redis, rt-mysql
public class RefreshTokenServicePerfTest {

    @Autowired
    private RefreshTokenService refreshTokenService;

    // 각 시나리오 수행 전 소량 호출로 워밍업
    // 초반 5~10% 구간은 시스템이 준비되느라 느린 경우가 많아 성능 측정에서 제외함 (steady-state 성능만 측정)

    // 토큰 저장 테스트: 1000개의 서로 다른 토큰 저장
    @Test
    void testSavePerformance() {
        // 워밍업
        for (int i = 0; i < 100; i++) {
            String uuid = UUID.randomUUID().toString();
            refreshTokenService.saveRefreshToken(uuid, "test-token");
        }

        // 테스트
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();

        for (int i = 0; i < 1000; i++) {
            String uuid = UUID.randomUUID().toString();
            refreshTokenService.saveRefreshToken(uuid, "test-token");
        }

        stopWatch.stop();
        System.out.println("[SAVE] 1000 tokens: " + stopWatch.getTotalTimeMillis() + "ms");
    }

    // 토큰 조회 테스트: 2000개의 서로 다른 토큰 중 1000개의 무작위 토큰 조회
    @Test
    void testInquiryPerformance() {
        // 테스트 수행 전 토큰저장
        final int PRELOAD = 2000;
        List<String> uuids = new ArrayList<>(PRELOAD);

        for (int i = 0; i < PRELOAD; i++) {
            String uuid = UUID.randomUUID().toString();
            uuids.add(uuid);
            refreshTokenService.saveRefreshToken(uuid, "test-token");
        }

        // 워밍업
        for (int i = 0; i < 100; i++) {
            String uuid = uuids.get(ThreadLocalRandom.current().nextInt(PRELOAD));
            refreshTokenService.inquiryRefreshToken(uuid);
        }

        // 테스트
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();

        for (int i = 0; i < 1000; i++) {
            String uuid = uuids.get(ThreadLocalRandom.current().nextInt(PRELOAD));
            refreshTokenService.inquiryRefreshToken(uuid);
        }

        stopWatch.stop();
        System.out.println("[INQUIRY] 1000 times: " + stopWatch.getTotalTimeMillis() + "ms");
    }

    // 토큰 삭제 테스트: 1000개의 서로 다른 토큰을 각각 한 번씩 삭제
    @Test
    void testDeletePerformance() {
        // 테스트 수행 전 토큰저장
        final int PRELOAD = 1100;
        List<String> uuids = new ArrayList<>(PRELOAD);

        for (int i = 0; i < PRELOAD; i++) {
            String uuid = UUID.randomUUID().toString();
            uuids.add(uuid);
            refreshTokenService.saveRefreshToken(uuid, "test-token");
        }

        // 워밍업
        for (int i = 0; i < 100; i++) {
            refreshTokenService.deleteRefreshToken(uuids.get(i));
        }

        // 테스트
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();

        for (int i = 100; i < PRELOAD; i++) {
            refreshTokenService.deleteRefreshToken(uuids.get(i));
        }

        stopWatch.stop();
        System.out.println("[DELETE] 1000 times: " + stopWatch.getTotalTimeMillis() + "ms");
    }
}
