package com.muse_eum.app.event.service;

import com.muse_eum.app.common.WebClient.openvidu.OpenViduClient;
import com.muse_eum.app.common.WebClient.openvidu.dto.ConnectionObjectDto;
import com.muse_eum.app.common.WebClient.openvidu.dto.SessionObjectDto;
import com.muse_eum.app.common.domain.Event;
import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.exception.BaseException;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.common.redis.dto.WaitingRoomSessionDto;
import com.muse_eum.app.common.redis.service.WaitingRoomSessionService;
import com.muse_eum.app.event.repository.EventRepository;
import com.muse_eum.app.room.dto.response.WaitingRoomResponseDto;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.sql.exec.internal.BaseExecutionContext;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventServiceImpl implements EventService{
    private final WaitingRoomSessionService waitingRoomSessionService;
    private final EventRepository eventRepository;
    private final OpenViduClient openViduClient;

    private final String ROLE_SUBSCRIBER = "SUBSCRIBER";

    @Override
    @Transactional
    public WaitingRoomResponseDto createWaitingRoom(Long eventId, String managerUuid) {
        // 매니저가 주관한 행사가 맞는지, 행사가 존재하는지 확인
        Event event = validateManagerOwnership(eventId, managerUuid);
        // 이미 존재하는 행사일 때
        final String waitingSessionId = RedisKeyGenerator.generateWaitingRoomSessionKey(eventId);

        waitingRoomSessionService.getWaitingRoomSession(eventId).ifPresent(existing -> {
            log.warn("행사는 이미 대기실이 생성되었습니다. eventId: {}, waitingSessionId: {}", eventId, waitingSessionId);
            throw new BaseException(BaseResponseStatus.DUPLICATE_WAITING_ROOM);
        });

        try {
            // OpenVidu 대기실 세션 생성
            SessionObjectDto newWaitingRoomSession = openViduClient.createSession(waitingSessionId);

            // 매니저 세션 연결 토큰 요청
            ConnectionObjectDto connection = openViduClient.createConnection(waitingSessionId, ROLE_SUBSCRIBER, managerUuid);
            // Redis에 대기실 세션 생성
            WaitingRoomSessionDto waitingRoomSessionDto = WaitingRoomSessionDto.active(eventId, managerUuid, waitingSessionId);
            waitingRoomSessionService.createWaitingRoomSession(eventId, waitingRoomSessionDto);

            return WaitingRoomResponseDto.builder()
                    .connection(connection)
                    .waitingRoomInfo(waitingRoomSessionDto)
                    .build();
        } catch(WebClientResponseException e) {
//            safeCloseOpenViduSession(waitingSessionId);
            log.error("Create waiting room failed (BaseException). eventId={}, sessionId={}, {}",
                    eventId, waitingSessionId, e.getResponseBodyAsString());
//            e.printStackTrace();
            throw new BaseException(BaseResponseStatus.OPENVIDU_API_ERROR);
        }
        catch(RuntimeException e) {
//            safeCloseOpenViduSession(waitingSessionId);
            log.error("Create waiting room failed (Runtime). eventId={}, sessionId={}",
                    eventId, waitingSessionId, e);
            throw e;
        }
    }


    /**
     * 에러 발생 시 세션 종료 메서드
     * @param sessionId
     */
    private void safeCloseOpenViduSession(String sessionId) {
        if (sessionId == null) return;
        try {
            openViduClient.closeSession(sessionId);
        } catch (Exception closeEx) {
            // 원인 예외를 덮지 않도록 경고 수준으로만 기록
            log.warn("Compensation closeSession failed. sessionId={}", sessionId, closeEx);
        }
    }

    /**
     * 매니저의 행사 권한 확인 메서드. 매니저가 주관한 행사가 맞는 경우 행사 정보 리턴
     * @param eventId
     * @param managerUuid
     * @return
     */
    private Event validateManagerOwnership(Long eventId, String managerUuid) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_EVENT));

        if (!event.getManagerUuid().equals(managerUuid)) {
            throw new BaseException(BaseResponseStatus.FORBIDDEN_EVENT);
        }
        return event;
    }
}
