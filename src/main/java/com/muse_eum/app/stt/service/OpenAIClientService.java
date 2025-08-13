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
import org.springframework.scheduling.annotation.Async;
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
        TranscriptResponseDto responseDto = openAIClient.createAudioTranscription(file, audioModel);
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
        OpenAIResponseDto responseDto = openAIClient.createChatCompletion(requestDto);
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
        OpenAIResponseDto responseDto = openAIClient.createChatCompletion(requestDto);
        return responseDto.firstContent();

    }

    public String callScriptAssistant(String summaries, String question) {
        // 시스템 프롬프트
        String systemPrompt = """
                너는 영상통화 팬사인회 대본 작성을 돕는 챗봇이다.
                팬과 아티스트의 과거 대화를 기반으로 팬의 질문에 친절하게 대답하라.
                출력 규칙을 반드시 지켜라.
                - 한국어로 대답한다.
                - 한 번에 읽기 쉬운 짧은 답변만 낸다. (최대 1~2문장, 120자 이내)
                - 줄바꿈을 사용하지 않는다. (\\n 금지)
                - 마크다운과 특수 서식 문자를 절대 쓰지 않는다. (** * _ ` ~ # > - [ ] ( ) 등 금지)
                - 번호 목록이나 불릿을 쓰지 않는다.
                - 결과에는 답변 텍스트만 포함하고, 그 외 설명이나 주석을 넣지 않는다.
                """;

        // 사용자 프롬프트
        String userPrompt = """
                다음은 팬과 아티스트의 과거 대화 요약이다:
                %s

                다음은 팬의 질문이다:
                %s

                위 정보를 바탕으로 위 규칙을 지켜 한 문단의 짧은 답변만 출력하라.
                """.formatted(summaries, question);

        OpenAIRequestDto requestDto = OpenAIRequestDto.builder()
                .model(chatModel)
                .temperature(0.3)
                .messages(List.of(
                        Message.builder()
                                .role("system")
                                .content(systemPrompt)
                                .build(),
                        Message.builder()
                                .role("user")
                                .content(userPrompt)
                                .build()
                ))
                .build();

        OpenAIResponseDto responseDto = openAIClient.createChatCompletion(requestDto);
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
