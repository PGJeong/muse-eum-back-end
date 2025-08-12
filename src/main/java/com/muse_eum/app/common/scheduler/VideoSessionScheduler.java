package com.muse_eum.app.common.scheduler;

public interface VideoSessionScheduler {
    void scheduleCallTimeEnd(String sessionId, String fanUuid, int callTime, int breakTime);
    void scheduleNextFanToken(Long eventId, String artistUuid, String fanUuid, String sessionId, int breakTime);
    void startIfIdle(Long eventId, String artistUuid, int breakTime);
    String feedFirstArtistIfNeeded(Long eventId, String firstArtistUuid, int breakSec);
    void cancelAllTasksForSession(String sessionId);
    void cancelCallTimer(String sessionId, String fanUuid);
}
