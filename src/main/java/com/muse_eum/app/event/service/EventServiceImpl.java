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

}
