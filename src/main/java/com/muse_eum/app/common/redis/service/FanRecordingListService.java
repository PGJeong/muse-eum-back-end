package com.muse_eum.app.common.redis.service;

import java.util.List;

public interface FanRecordingListService {
    void appendRecording(long eventId, String fanUuid, String recordingId);
    List<String> getRecordings(long eventId, String fanUuid);
    long getRecordingListSize(long eventId, String fanUuid);
    void clearRecordings(long eventId, String fanUuid); // 후처리 끝나고 정리
}
