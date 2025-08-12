package com.muse_eum.app.stt.service;

import com.muse_eum.app.stt.config.OpenAIConfig;
import com.muse_eum.app.stt.dto.SummaryRequestDto;
import com.muse_eum.app.stt.dto.SummaryResponseDto;
import com.muse_eum.app.stt.dto.TranscriptResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

@FeignClient(
        name = "openai-service",
        url = "${openai-service.urls.base-url}",
        configuration = OpenAIConfig.class
)
public interface OpenAIClient {

    @PostMapping(value = "${openai-service.urls.create-transcription-url}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    TranscriptResponseDto createTranscription(
            @RequestPart("file") MultipartFile file,
            @RequestPart("model") String model
    );

    @PostMapping(value = "${openai-service.urls.summary-transcription-url}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    SummaryResponseDto summaryTranscription(@RequestBody SummaryRequestDto requestDto);
}
