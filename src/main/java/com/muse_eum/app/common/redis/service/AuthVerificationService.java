package com.muse_eum.app.common.redis.service;

public interface AuthVerificationService {
    /**
     * 특정 팬의 행사 본인 인증 결과를 저장
     *
     * @param verified 본인 인증 성공 시 true / 실패 시 false
     */
    void saveAuthVerification(Long eventId, String fanUuid, Boolean verified);

    /**
     * 특정 팬의 행사 본인 인증 결과를 조회.
     *
     * @return 본인 인증 성공 여부 (null이면 정보 없음 => false )
     */
    Boolean getAuthVerification(Long eventId, String fanUuid);

    /**
     * 본인 인증 결과 삭제
     */
    Boolean deleteAuthVerification(Long eventId, String fanUuid);
}
