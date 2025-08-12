package com.muse_eum.app.stt.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.muse_eum.app.auth.repository.ArtistProfileRepository;
import com.muse_eum.app.auth.repository.FanProfileRepository;
import com.muse_eum.app.auth.repository.UserRepository;
import com.muse_eum.app.common.domain.User;
import com.muse_eum.app.common.enums.UserType;
import com.muse_eum.app.common.redis.RedisHandler;
import com.muse_eum.app.common.redis.RedisKeyGenerator;
import com.muse_eum.app.stt.dto.ConversationMessage;
import com.muse_eum.app.stt.service.CustomMultipartFile.AudioFmt;
import java.util.Base64;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.MapRecord;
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
    private final ArtistProfileRepository artistProfileRepository;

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
            String fanLang = fanProfileRepository.findByUuid(fanUuid).get().getLanguage();
            final String artistLang = "ko";
            String textForFan = fanLang.equalsIgnoreCase("ko")
                    ? text
                    : openAIClientService.translateText(text, fanLang);

            String speaker = null;
            User user = userRepository.findByUuid(speakerUuid)
                    .orElseThrow(() -> new IllegalArgumentException("No user found"));
            if (user.getType() == UserType.FAN) {
                speaker = "FAN";
            } else if (user.getType() == UserType.ARTIST) {
                speaker = "ARTIST";
            }
            ConversationMessage msg = ConversationMessage.builder()
                    .speaker(speaker)
                    .message(text)
                    .build();

            String key = RedisKeyGenerator.generateSttKey(eventId, artistUuid, fanUuid);
            log.info("key : {}", objectMapper.writeValueAsString(msg));
            redisHandler.rightPushList(key, objectMapper.writeValueAsString(msg));
            //sse

        } catch (Exception e) {
            log.error("[STT] worker error", e);
        }
    }
}
