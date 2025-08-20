package com.muse_eum.app.common.redis.service;

import com.muse_eum.app.stt.dto.SessionRequestDto;

import java.util.List;

public interface SttSessionCollectorService {
    
    /**
     * STT 세션 정보를 Redis에 추가
     * @param eventId 이벤트 ID
     * @param sessionRequestDto STT 세션 정보
     */
    void addSttSession(Long eventId, SessionRequestDto sessionRequestDto);
    
    /**
     * 이벤트의 모든 STT 세션 정보 조회
     * @param eventId 이벤트 ID  
     * @return STT 세션 정보 리스트
     */
    List<SessionRequestDto> getAllSttSessions(Long eventId);
    
    /**
     * 이벤트의 STT 세션 정보 삭제 (배치 처리 완료 후)
     * @param eventId 이벤트 ID
     */
    void clearSttSessions(Long eventId);
}