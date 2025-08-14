package com.muse_eum.app.common.openvidu;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.muse_eum.app.common.openvidu.dto.*;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.exception.BaseException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class OpenViduClient {
    private final WebClient openViduWebClient;
    private final ObjectMapper objectMapper;

    public SessionObjectDto createSession(String customSessionId) {
        Map<String, String> body = Map.of("customSessionId", customSessionId);
//        log.info("✨✨✨✨✨ customSessionId: {}  ✨✨✨✨✨", customSessionId);

        try {
            SessionObjectDto sessionObject = openViduWebClient.post()
                    .uri("/sessions")
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(SessionObjectDto.class)
                    .block();
            log.info("Session is created: {}", customSessionId);
            return sessionObject;
        } catch (WebClientResponseException.Conflict e) { // 409. 이미 세션 id 가 존재할 때
            // 이미 같은 customSessionId 세션이 있으면 OpenVidu가 409를 돌려줌 :contentReference[oaicite:0]{index=0}
            log.error("이미 생성된 세션 아이디 : {}, {}", customSessionId , e.getResponseBodyAsString(), e);
            return getSession(customSessionId);
        } catch (WebClientResponseException e) {
            log.error("WebClientResponseException {} : ", e.getResponseBodyAsString(), e);
            throw e;
        }
    }

    public SessionObjectDto getSession(String customSessionId) {
            return openViduWebClient.get()
                    .uri("/sessions/{id}", customSessionId)
                    .retrieve()
                    .bodyToMono(SessionObjectDto.class)
                    .block();
//        try {
//        } catch(WebClientResponseException.NotFound e) {
//            throw e;
//        }
    }

    public ConnectionObjectDto createConnection(String sessionId, String role, String userUuid, String serviceRole)  {
        try {
            Map<String, Object> data = Map.of("userUuid", userUuid, "serviceRole", serviceRole);
            Map<String, Object> body = Map.of(
                    "role", role,
                    "data", objectMapper.writeValueAsString(data));
            log.info("커넥션 생성 시 session id: {}" , sessionId);
            return openViduWebClient.post()
                    .uri("/sessions/{id}/connection", sessionId)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(ConnectionObjectDto.class)
                    .block();
        } catch(JsonProcessingException e) {
            throw new IllegalStateException("JSON 직렬화 실패", e);
        } catch (WebClientResponseException.NotFound e) {           // 404 → 세션 없음
            log.error("OpenVidu session {} not found (404) error: {}", sessionId, e.getResponseBodyAsString(), e);
            throw e;

        } catch (WebClientResponseException.Forbidden e) {          // 403 → 세션 닫힘
            log.error("OpenVidu 403 when creating connection: error: {}", e.getResponseBodyAsString(), e);
            throw e;

        } catch (WebClientResponseException e) {                    // 그 밖의 4xx / 5xx
            log.error("OpenVidu REST error: {}", e.getResponseBodyAsString(), e);
            throw e;
        }
    }

    public void closeSession(String sessionId) {
        try {
            openViduWebClient.delete()
                    .uri("/sessions/{id}", sessionId)
                    .retrieve()
                    .toBodilessEntity()   // 응답 바디 필요 없음
                    .block();             // 동기 블록

            log.info("OpenVidu 세션 종료 완료: {}", sessionId);

        } catch (WebClientResponseException.NotFound e) {        // 404: 이미 종료 또는 존재하지 않음
            log.error("종료하려는 세션이 존재하지 않음(404): {} message: {}", sessionId, e.getResponseBodyAsString(), e);
            throw new BaseException(BaseResponseStatus.NO_EXIST_SESSION);
        } catch (WebClientResponseException.Forbidden e) {       // 403: 세션이 이미 closed 상태
            log.error("세션이 이미 닫혀 있거나 권한 없음(403): {}, message: {}", sessionId, e.getResponseBodyAsString(), e);
            throw new BaseException(BaseResponseStatus.FORBIDDEN_SESSION);
        } catch (WebClientResponseException e) {                 // 기타 4xx/5xx
            log.error("OpenVidu 세션 종료 실패: {} message: {}", sessionId, e.getResponseBodyAsString(), e);
            throw new BaseException(BaseResponseStatus.OPENVIDU_API_ERROR);
        }
    }

    public void closeConnection(String sessionId, String connectionId) {
        try {
            openViduWebClient.delete()
                    .uri("/sessions/{sessionId}/connection/{connectionId}", sessionId, connectionId)
                    .retrieve()
                    .toBodilessEntity()
                    .block();

            log.info("OpenVidu 연결 종료 완료 - Session: {}, Connection: {}", sessionId, connectionId);
        } catch (WebClientResponseException.NotFound e) {
            log.error("종료하려는 연결이 존재하지 않음(404) - Session: {}, Connection: {}, Error: {}",
                    sessionId, connectionId, e.getResponseBodyAsString(), e);
            // 이미 종료된 연결이므로 예외를 다시 던지지 않음
        } catch (WebClientResponseException.Forbidden e) {
            log.error("연결 종료 권한 없음(403) - Session: {}, Connection: {}, Error: {}",
                    sessionId, connectionId, e.getResponseBodyAsString(), e);
            throw new BaseException(BaseResponseStatus.FORBIDDEN_SESSION);
        } catch (WebClientResponseException e) {
            log.error("OpenVidu 연결 종료 실패 - Session: {}, Connection: {}, Error: {}",
                    sessionId, connectionId, e.getResponseBodyAsString(), e);
            throw new BaseException(BaseResponseStatus.OPENVIDU_API_ERROR);
        }
    }

    public Mono<RecordingResponseDto> startRecording(String sessionId, String name) {
        RecordingStartRequestDto body = RecordingStartRequestDto.builder()
                .session(sessionId)
                .name(name)
                .hasAudio(true)
                .hasVideo(true)
                .outputMode("COMPOSED")
                .recordingLayout("BEST_FIT")
                .build();

        return openViduWebClient.post()
                .uri("/recordings/start")
                .bodyValue(body)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, resp -> resp.bodyToMono(String.class)
                        .map(msg -> new IllegalStateException("OpenVidu start 4xx: " + resp.statusCode() + " - " + msg)))
                .onStatus(HttpStatusCode::is5xxServerError, resp -> resp.bodyToMono(String.class)
                        .map(msg -> new IllegalStateException("OpenVidu start 5xx: " + msg)))

                .bodyToMono(RecordingResponseDto.class)
                .retryWhen(Retry.backoff(3, Duration.ofMillis(200))  // 짧게 재시도 2~3회
                        .filter(ex -> ex instanceof WebClientResponseException.ServiceUnavailable))
                .timeout(Duration.ofSeconds(8));
    }


    public Mono<RecordingResponseDto> stopRecording(String recordingId) {
        return openViduWebClient.post()
                .uri("/recordings/stop/{id}", recordingId)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, resp -> resp.bodyToMono(String.class)
                        .map(msg -> new IllegalStateException("OpenVidu stop 4xx: " + resp.statusCode() + " - " + msg)))
                .onStatus(HttpStatusCode::is5xxServerError, resp -> resp.bodyToMono(String.class)
                        .map(msg -> new IllegalStateException("OpenVidu stop 5xx: " + msg)))
                .bodyToMono(RecordingResponseDto.class)
                .retryWhen(Retry.backoff(3, Duration.ofMillis(200))  // 짧게 재시도 2~3회
                        .filter(ex -> ex instanceof WebClientResponseException.ServiceUnavailable))
                .timeout(Duration.ofSeconds(8));
    }


    public Mono<RecordingResponseDto> getRecording(String recordingId) {
        return openViduWebClient.get()
                .uri("/recordings/{id}", recordingId)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, resp -> resp.bodyToMono(String.class)
                        .map(msg -> new IllegalStateException("OpenVidu get recording 4xx: " + resp.statusCode() + " - " + msg)))
                .bodyToMono(RecordingResponseDto.class)
                .timeout(Duration.ofSeconds(5));
    }

}
