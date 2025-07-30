package com.muse_eum.app.common.redis.service;
import java.util.*;

public interface MeetingRoomEnteredFanService {

    /**
     * 특정 아티스트 세션에 입장 중인 팬 정보를 추가하거나 업데이트
     */
    void addEnteredFan(Long eventId, String artistUuid, String fanUuid);
    /**
     * 특정 아티스트 세션에 입장 중인 팬 정보 조회
     * @return 입장 중인 팬 정보 (Map 형태로 반환)
     */
    Map<Object, Object> getEnteredFans(Long eventId, String artistUuid);

    /**
     * 특정 아티스트 세션의 입장 중인 팬 정보를 삭제
     */
    Boolean deleteEnteredFans(Long eventId, String artistUuid);
}
