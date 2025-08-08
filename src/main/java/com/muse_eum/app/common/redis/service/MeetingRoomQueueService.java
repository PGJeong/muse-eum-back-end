package com.muse_eum.app.common.redis.service;

import java.util.*;

public interface MeetingRoomQueueService {
    /**
     * 특정 아티스트의 세션 대기 큐에 팬을 추가 (오른쪽으로 푸시) [cite: 41]
     */
    void addFanToArtistQueue(Long eventId, String artistUuid, String fanUuid);

    /**
     * 특정 아티스트의 세션 대기 큐에서 가장 먼저 입장할 (0번째) 팬을 조회
     *
     * @return 첫 번째 팬 UUID (없으면 null)
     */
    String getFirstFanInArtistQueue(Long eventId, String artistUuid);

    /**
     * 특정 아티스트의 세션 대기 큐에서 팬을 제거
     *
     * @return 제거 성공 여부
     */
    Long removeFanFromArtistQueue(Long eventId, String artistUuid, String fanUuid); // Long은 삭제된 요소의 개수를 나타냄

    /**
     * 특정 아티스트의 세션 대기 큐를 삭제
     */
    Boolean deleteArtistQueue(Long eventId, String artistUuid);
    Boolean deleteArtistQueue(String key);

    Long getMeetingQueueSize(Long eventId, String artistUuid);
    String popFanFromQueue(Long eventId, String artistUuid);

}
