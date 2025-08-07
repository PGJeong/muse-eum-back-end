package com.muse_eum.app.room.service;

import com.muse_eum.app.common.openvidu.dto.ConnectionObjectDto;
import com.muse_eum.app.common.redis.dto.FanStatusDto;

public interface FanWaitingQueueService {
    /**
     * 이벤트 시작 시 첫 아티스트에게 팬을 배정합니다.
     * 팬이 있으면 artist 큐로 이동시키고, 세션을 시작시킵니다.
     *
     * @param eventId 이벤트 ID
     * @param firstArtistUuid 첫 아티스트 UUID
     * @param breakSec 첫 휴식 시간(초)
     * @return 이동된 팬의 UUID (없으면 null)
     */
    String feedFirstArtistIfNeeded(Long eventId, String firstArtistUuid, int breakSec);

    /**
     * 다음 팬을 세션에 연결하는 로직을 처리합니다.
     * 락을 걸고 다음 팬을 pop하여 토큰 생성 및 스케줄링을 진행합니다.
     *
     * @param eventId 이벤트 ID
     * @param artistUuid 아티스트 UUID
     * @param sessionId OpenVidu 세션 ID
     * @param breakTime 다음 팬 입장 전 휴식 시간(초)
     */
    void processNextFan(Long eventId, String artistUuid, String sessionId, int breakTime);

    /**
     * OpenVidu 세션에 팬을 위한 연결 토큰을 생성하고 반환합니다.
     *
     * @param sessionId 세션 ID
     * @param fanUuid 팬 UUID
     * @return 팬을 위한 OpenVidu 연결 객체
     */
    ConnectionObjectDto prepareFanConnection(String sessionId, String fanUuid);

    /**
     * 현재 팬을 다음 아티스트의 대기 큐로 이동시킵니다.
     * 다음 아티스트가 없으면 팬 상태 정보를 삭제합니다.
     *
     * @param eventId 이벤트 ID
     * @param fanUuid 팬 UUID
     * @param fanStatusDto 팬 상태 정보
     */
    void moveFanNextArtistWaitingQueue(Long eventId, String fanUuid, FanStatusDto fanStatusDto);

    /**
     * 이벤트가 종료되었는지 확인합니다.
     * - 대기실과 모든 아티스트 큐가 비어있는 경우 종료
     *
     * @param eventId 이벤트 ID
     * @return true: 종료됨 / false: 아직 팬이 남아 있음
     */
    boolean isEventFinished(Long eventId);
}
