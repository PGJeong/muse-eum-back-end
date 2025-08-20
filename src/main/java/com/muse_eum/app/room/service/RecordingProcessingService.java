package com.muse_eum.app.room.service;

public interface RecordingProcessingService {
    /**
     * 팬 한 명의 전체 이벤트 여정이 끝났을 때,
     * 해당 팬과 관련된 모든 녹화본을 후처리합니다.
     * @param fanUuid 대상 팬의 UUID
     * @param eventId 해당 이벤트의 ID
     */
    void processFanRecordings(String fanUuid, Long eventId);
}
