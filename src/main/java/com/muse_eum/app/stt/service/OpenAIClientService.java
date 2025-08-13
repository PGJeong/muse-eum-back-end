package com.muse_eum.app.stt.service;

import com.muse_eum.app.stt.dto.ConversationMessage;
import com.muse_eum.app.stt.dto.Message;
import com.muse_eum.app.stt.dto.OpenAIRequestDto;
import com.muse_eum.app.stt.dto.OpenAIResponseDto;
import com.muse_eum.app.stt.dto.TranscriptResponseDto;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Slf4j
public class OpenAIClientService {

    private final OpenAIClient openAIClient;
    @Value("${openai-service.audio-model}")
    private String audioModel;
    @Value("${openai-service.chat-model}")
    private String chatModel;

    public String createTranscription(MultipartFile file) {
        TranscriptResponseDto responseDto = openAIClient.createTranscription(file, audioModel);
        return responseDto.getText();
    }

    public String summaryTranscription(List<ConversationMessage> conversationMessages, Double temperature) {
        String content = jsontoString(conversationMessages);
        OpenAIRequestDto requestDto = OpenAIRequestDto.builder()
                .model(chatModel)
                .messages(List.of(
                        Message.builder().role("system")
                                .content("너는 대화 요약가야. 핵심만 한국어로 3문장 이내로 정리하고, 불필요한 반복은 제거해줘.")
                                .build(),
                        Message.builder().role("user").content(content).build()
                ))
                .temperature(temperature)
                .build();
        OpenAIResponseDto responseDto = openAIClient.summaryTranscription(requestDto);
        return responseDto.firstContent();
    }

    public String translateText(String text, String lang) {
        if (text == null || text.isBlank()) {
            return text;
        }
        OpenAIRequestDto requestDto = OpenAIRequestDto.builder()
                .model(chatModel)
                .temperature(0.1)
                .messages(List.of(
                        Message.builder()
                                .role("system")
                                .content("""
                                        You are a professional translator.
                                        Translate the user's text into %s.
                                        Return ONLY the translated text.
                                        """.formatted(lang))
                                .build(),
                        Message.builder()
                                .role("user")
                                .content(text)
                                .build()
                ))
                .build();
        OpenAIResponseDto responseDto = openAIClient.summaryTranscription(requestDto);
        return responseDto.firstContent();

    }

    private String jsontoString(List<ConversationMessage> conversationMessages) {
        StringBuilder stringBuilder = new StringBuilder(4096);
        for (ConversationMessage message : conversationMessages) {
            if (message.getSpeaker() == null || message.getMessage() == null) {
                continue;
            }
            stringBuilder.append(message.getSpeaker()).append(": ").append(message.getMessage()).append('\n');
        }
        return stringBuilder.toString();
    }
}
