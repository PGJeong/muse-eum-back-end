package com.muse_eum.app.stt.config;

import com.muse_eum.app.common.redis.dto.VideoSessionDto;
import com.muse_eum.app.common.redis.service.VideoSessionService;
import com.muse_eum.app.stt.service.CustomMultipartFile;
import com.muse_eum.app.stt.service.OpenAIClientService;
import com.muse_eum.app.stt.service.SttService;
import java.nio.ByteBuffer;
import java.security.Principal;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.socket.BinaryMessage;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.BinaryWebSocketHandler;

@Component
@AllArgsConstructor
public class AudioWebSocketHandler extends BinaryWebSocketHandler {

    private final VideoSessionService videoSessionService;
    private final OpenAIClientService openAIClientService;
    private final SttService sttService;

    @Override
    protected void handleBinaryMessage(WebSocketSession session, BinaryMessage message) throws Exception {
        ByteBuffer buf = message.getPayload();
        byte[] audioData = new byte[buf.remaining()];
        buf.get(audioData);

//        MultipartFile audioFile = new CustomMultipartFile(audioData, "audio.webm", "audio/webm");
        String uuid = session.getPrincipal().getName(); // 인증 주체 UUID
        String sessionId = (String) session.getAttributes().get("sessionId");
        Long eventId = (Long) session.getAttributes().get("eventId");
        String artistUuid = (String) session.getAttributes().get("artistUuid");
        String fanUuid = (String) session.getAttributes().get("fanUuid");

//        String text = openAIClientService.createTranscription(audioFile);
        sttService.enque(uuid, sessionId, eventId, artistUuid, fanUuid, audioData);
    }

    @Override //연결 성공 시 인증 정보 가져오기
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Principal principal = session.getPrincipal();
        if (!(principal instanceof Authentication auth) || !auth.isAuthenticated()) {
            session.close(CloseStatus.NOT_ACCEPTABLE.withReason("Unauthenticated"));
            return;
        }
        String uuid = principal.getName();

        String sessionId = (String) session.getAttributes().get("sessionId");
        Long eventId = (Long) session.getAttributes().get("eventId");
        String artistUuid = (String) session.getAttributes().get("artistUuid");
        String fanUuid = (String) session.getAttributes().get("fanUuid");

        if (sessionId == null || eventId == null || artistUuid == null) {
            session.close(CloseStatus.PROTOCOL_ERROR.withReason("Missing session context"));
            return;
        }

        //아티스트 측에서 fanUuid가 없는경우 재조회
        if (uuid.equals(artistUuid)) {
            if (fanUuid == null || fanUuid.isBlank()) {
                // 짧은 재시도(웹훅/상태 업데이트 지연 흡수)
                for (int i = 0; i < 5 && (fanUuid == null || fanUuid.isBlank()); i++) {
                    Thread.sleep(80);
                    fanUuid = videoSessionService.getVideoSession(sessionId)
                            .map(VideoSessionDto::getCurrentFanUuid).orElse(null);
                }
                if (fanUuid == null || fanUuid.isBlank()) {
                    session.close(CloseStatus.NOT_ACCEPTABLE.withReason("No current fan"));
                    return;
                }
            }
        } else { // FAN
            if (!uuid.equals(fanUuid)) {
                session.close(CloseStatus.NOT_ACCEPTABLE.withReason("Not current fan"));
                return;
            }
        }
        //최종 fanUuid 저장
        session.getAttributes().put("fanUuid", fanUuid);
    }
}
