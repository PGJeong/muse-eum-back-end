package com.muse_eum.app.common.scheduler;

public interface VideoSessionScheduler {
    public void scheduleCallTimeEnd(Long eventId, String artistUuid, String fanUuid, String sessionId, int callTime, int breakTime);
    public void scheduleNextFanToken(Long eventId, String artistUuid, String fanUuid, String sessionId, int breakTime);

}
