package com.muse_eum.app.common.WebClient.openvidu;


import com.fasterxml.jackson.databind.JsonNode;
import com.muse_eum.app.common.WebClient.openvidu.dto.SessionObjectDto;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.exception.BaseException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class OpenViduClient {
    private final WebClient openViduWebClient;

    public SessionObjectDto createSession(String customSessionId) {
        Map<String, String> body = Map.of("customSessionId", customSessionId);

        try {
            SessionObjectDto sessionObject = openViduWebClient.post()
                    .uri("/sessions")
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(SessionObjectDto.class)
                    .block();
            log.debug("Session is created: {}", customSessionId);
            return sessionObject;
        } catch (WebClientResponseException.Conflict e) { // 409. 이미 세션 id 가 존재할 때
            // 이미 같은 customSessionId 세션이 있으면 OpenVidu가 409를 돌려줌 :contentReference[oaicite:0]{index=0}
            log.debug("Session id already exists : {}", customSessionId);
            return getSession(customSessionId);
        } catch (WebClientResponseException e) {
            log.error("WebClientResponseException {} : ", e.getMessage());
            throw new BaseException(BaseResponseStatus.OPENVIDU_API_ERROR);
        }
    }

    public SessionObjectDto getSession(String customSessionId) {
        try {
            return openViduWebClient.get()
                    .uri("/sessions/{id}", customSessionId)
                    .retrieve()
                    .bodyToMono(SessionObjectDto.class)
                    .block();
        } catch(WebClientResponseException.NotFound e) {
            throw new BaseException(BaseResponseStatus.NO_EXIST_SESSION);
        }
    }

}
