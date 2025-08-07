package com.muse_eum.app.common.scheduler;

import com.muse_eum.app.common.WebClient.openvidu.OpenViduClient;
import com.muse_eum.app.common.redis.service.VideoSessionService;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RScheduledExecutorService;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class VideoSessionSchedulerImpl implements VideoSessionScheduler {
//    private static final String SCHEDULER_NAME = "fan-meeting-scheduler";
    private final RedissonClient redissonClient;
    private final OpenViduClient openViduClient;
    private final VideoSessionService videoSessionService;

    private String getSchedulerName(String artistUuid) {
        return "fan-meeting-scheduler-" + artistUuid;
    }

    /**
     * callTime 후 실행될 자동 퇴장 스케줄링
     */
    @Override
    public void scheduleCallTimeEnd(Long eventId, String artistUuid, String fanUuid, String sessionId, int callTime) {
        String scheduleName = getSchedulerName(artistUuid);
        RScheduledExecutorService scheduler = redissonClient.getExecutorService(scheduleName);

        // callTime 끝난 후  자동 퇴장 시키기
         scheduler.schedule(runCallTimeEnd(sessionId), callTime, TimeUnit.SECONDS);

    }

    @Override
    public void scheduleNextFanToken(Long eventId, String artistUuid, String fanUuid, String sessionId, int breakTime) {
        String scheduleName = getSchedulerName(artistUuid);
        RScheduledExecutorService scheduler = redissonClient.getExecutorService(scheduleName);

        scheduler.schedule(runBreakTimeEnd(sessionId), breakTime, TimeUnit.SECONDS); 
    }

    private Runnable runBreakTimeEnd(String sessionId) {
        return null;
    }

    private Runnable runCallTimeEnd(String sessionId) {
        // callTime 끝난 후 퇴장
        openViduClient.closeSession(sessionId);

        // 비디오 세션 상태 변경
        videoSessionService.updateVideoSessionStatusOutFan(sessionId);

        // 대기 큐에서 다음팬 꺼내오기
        // 대기 큐에서 다다음 팬 토큰 요청하기 (미리 저장해놓기)
        // sse로 아티스트에게 다음 팬 정보 전달
        return null;
    }
}
