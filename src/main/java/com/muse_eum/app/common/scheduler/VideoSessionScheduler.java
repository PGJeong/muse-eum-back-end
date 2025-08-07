package com.muse_eum.app.common.scheduler;

public interface VideoSessionScheduler {
    public void scheduleCallTimeEnd(String sessionId, int callTime, int breakTime);
    public void scheduleNextFanToken(Long eventId, String artistUuid, String fanUuid, String sessionId, int breakTime);
    public void startIfIdle(Long eventId, String artistUuid, String sessionId, int breakTime);
}
