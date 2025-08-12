package com.muse_eum.app.common.redis.service;

public interface FinishedFansService {
    void markFinished(Long eventId, String fanUuid);
    boolean isFinished(Long eventId, String fanUuid);
    void removeFinished(Long eventId, String fanUuid);  // 특정 팬 삭제
    void clearAllFinished(Long eventId);

}