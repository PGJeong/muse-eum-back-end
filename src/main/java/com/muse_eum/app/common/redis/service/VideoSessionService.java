package com.muse_eum.app.common.redis.service;

import com.muse_eum.app.common.enums.SessionStatus;
import com.muse_eum.app.common.redis.dto.VideoSessionDto;
import java.util.Map;
import java.util.Optional;

public interface VideoSessionService {
    /**
     * 특정 영상 통화 세션의 메타 정보를 생성
     *
     * @param sessionDto 세션 정보 DTO
     */
    void createVideoSession(Long eventId, String artistUuid, VideoSessionDto sessionDto);

    /**
     * /** 특정 영상 통화 세션의 메타 정보를 업데이트
     *
     * @param sessionDto 세션 정보 DTO
     */
    void updateVideoSession(Long eventId, String artistUuid, VideoSessionDto sessionDto);

    /**
     * 특정 영상 통화 세션의 정보를 조회합니다.
     *
     * @return 영상 통화 세션 정보 (Map 형태로 반환)
     */
    Optional<VideoSessionDto> getVideoSession(Long eventId, String artistUuid);
    Optional<VideoSessionDto> getVideoSession(String videoSessionKey);
    /**
     * 특정 영상 통화 세션의 상태를 업데이트합니다.
     *
     */
    void updateVideoSessionStatusEnteredFan(Long eventId, String artistUuid, String fanUuid, String connectionId);
    void updateVideoSessionStatusEnteredFan(String key, String fanUuid, String connectionId);

    void updateVideoSessionStatusOutFan(Long eventId, String artistUuid);
    void updateVideoSessionStatusOutFan(String key);

    void updateVideoSessionStatus(Long eventId, String artistUuid, SessionStatus status);
//    void updateVideoSessionRecordingId(String key, String recordingId);
    /**
     * 특정 영상 통화 세션 정보를 삭제합니다.
     *
     * @return 삭제 성공 시 - true / 실패 시 - false
     */
    Boolean deleteVideoSession(Long eventId, String artistUuid);
    Boolean deleteVideoSession(String key);
}
