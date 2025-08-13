package com.muse_eum.app.stt.service;

import com.muse_eum.app.stt.config.OpenAIConfig;
import com.muse_eum.app.stt.dto.OpenAIRequestDto;
import com.muse_eum.app.stt.dto.OpenAIResponseDto;
import com.muse_eum.app.stt.dto.TranscriptResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

// 코드를 직접 작성하지 않아도, OpenFeign이 이 인터페이스를 보고 원격 API 호출용 구현체를 스프링 빈으로 만듦
// OpenFeign이 인터페이스 메서드를 보고 HTTP 요청 템플릿(RequestTemplate) 생성
// - HTTP 메서드 (POST)
// - URL (base-url + @PostMapping 경로)
// - Content-Type/Accept
// - Body(JSON, multipart 등)
@FeignClient(
        name = "openai-service",
        url = "${openai-service.urls.base-url}",
        configuration = OpenAIConfig.class
)
public interface OpenAIClient {
    // 오디오 전사 생성
    @PostMapping(value = "${openai-service.urls.create-transcription-url}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    TranscriptResponseDto createAudioTranscription(
            @RequestPart("file") MultipartFile file,
            @RequestPart("model") String model
    );

    // 채팅 완료 생성
    @PostMapping(value = "${openai-service.urls.chat-transcription-url}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    OpenAIResponseDto createChatCompletion(@RequestBody OpenAIRequestDto requestDto);
}
