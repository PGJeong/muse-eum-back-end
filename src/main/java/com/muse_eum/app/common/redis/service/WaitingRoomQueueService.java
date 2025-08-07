package com.muse_eum.app.common.redis.service;

import com.muse_eum.app.common.redis.dto.FanInQueueDto;

public interface WaitingRoomQueueService {
    /**
     * 대기실 큐에 팬을 추가합니다. (스코어를 사용하여 순서 정렬. 스코어는 영상통화 순서 오름차순)
     *
     * @return 추가 성공 여부
     */
    Boolean addFanToQueue(Long eventId, String fanUuid, Integer order);

    /**
     * 대기실 큐에서 가장 먼저 입장할 (스코어가 가장 낮은) 팬을 조회
     *
     * @return 첫 번째 팬 정보 (없으면 null)
     */
    Object getFirstFanInQueue(Long eventId);

    /**
     * 대기실 큐에서 특정 팬을 제거
     *
     * @return 제거 성공 여부
     */
    Boolean removeFanFromQueue(Long eventId, String fanUuid);

    /**
     * 대기실 큐를 삭제합
     *
     * @return 삭제 성공 여부
     */
    Boolean deleteWaitingRoomQueue(Long eventId);

    String popFanFromWaitingRoomQueue(Long eventId);
    Long getWaitingRoomQueueSize(Long eventId);

}
