package com.muse_eum.app.stt.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.muse_eum.app.auth.repository.ArtistProfileRepository;
import com.muse_eum.app.auth.repository.FanProfileRepository;
import com.muse_eum.app.auth.repository.UserRepository;
import com.muse_eum.app.common.domain.User;
import com.muse_eum.app.common.redis.RedisHandler;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.common.sse.service.SseEmitterService;
import com.muse_eum.app.stt.dto.ConversationMessage;
import com.muse_eum.app.stt.service.CustomMultipartFile.AudioFmt;

import java.time.Duration;
import java.util.Base64;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
@RequiredArgsConstructor
@Slf4j
public class SttWorker implements StreamListener<String, MapRecord<String, String, String>> {

    private final OpenAIClientService openAIClientService;
    private final UserRepository userRepository;
    private final RedisHandler redisHandler;
    private final ObjectMapper objectMapper;
    private final FanProfileRepository fanProfileRepository;
    private final SseEmitterService sseEmitterService;
    private final StringRedisTemplate redisTemplate;

    @Override
    public void onMessage(MapRecord<String, String, String> message) {
        try {
            Map<String, String> map = message.getValue();
            String speakerUuid = map.get("speakerUuid");
            String sessionId = map.get("sessionId");
            Long eventId = Long.valueOf(map.get("eventId"));
            String fanUuid = map.get("fanUuid");
            String artistUuid = map.get("artistUuid");
            byte[] audio = Base64.getDecoder().decode(map.get("audio"));

            var fmt = AudioFmt.guess(audio);
            if (fmt == null) {
                log.warn("[STT] 청크가 디코더블한 파일이 아님(헤더 없음/깨짐). Whisper 호출 건너뜀.");
                return;
            }
            MultipartFile audioFile = new CustomMultipartFile(audio, "file", "chunk" + fmt.ext, fmt.ct);
            String text = openAIClientService.createTranscription(audioFile);
            log.info("text : {}", text);
            if (text == null || text.isBlank()) {
                return;
            }

            User user = userRepository.findByUuid(speakerUuid)
                    .orElseThrow(() -> new IllegalArgumentException("No user found"));
            final String speaker = switch (user.getType()) {
                case FAN -> "FAN";
                case ARTIST -> "ARTIST";
                default -> throw new IllegalStateException("Unsupported user type: " + user.getType());
            };
            ConversationMessage msg = ConversationMessage.builder()
                    .speaker(speaker)
                    .message(text)
                    .build();

            String fanLang = fanProfileRepository.findByUuid(fanUuid).orElseThrow(
                    () -> new IllegalArgumentException("no user found")).getLanguage();

            String sseUserUuid = null;   // 이 사용자가 자막을 본다
            String sseSubtitle = null;   // 번역된 자막 텍스트
            if (!fanLang.equals("ko") && speaker.equals("FAN")) {
                sseUserUuid = artistUuid;
                sseSubtitle = openAIClientService.translateText(text, "ko");
            } else if (!fanLang.equals("ko") && speaker.equals("ARTIST")) {
                sseUserUuid = fanUuid;
                sseSubtitle = openAIClientService.translateText(text, fanLang);
            }

            String key = RedisKeyGenerator.generateSttKey(eventId, artistUuid, fanUuid);
            log.info("key : {}", objectMapper.writeValueAsString(msg));
            redisHandler.rightPushList(key, objectMapper.writeValueAsString(msg));
            // ★ 추가: 마지막 수신 시각(밀리초) 기록(유효기간 10분)
            String lastKey = "stt:last:" + eventId + ":" + artistUuid + ":" + fanUuid;
            redisTemplate.opsForValue().set(lastKey, String.valueOf(System.currentTimeMillis()), Duration.ofMinutes(10));
            //sse
            if (sseUserUuid != null && sseSubtitle != null && !sseSubtitle.isBlank()) {
                sseEmitterService.sendTranscriptToUser(eventId, sseUserUuid, sseSubtitle);
            }
        } catch (Exception e) {
            log.error("[STT] worker error", e);
        }
    }
}
