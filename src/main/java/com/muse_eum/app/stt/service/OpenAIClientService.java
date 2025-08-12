package com.muse_eum.app.stt.service;

import com.muse_eum.app.stt.config.OpenAIConfig;
import com.muse_eum.app.stt.dto.TranscriptResponseDto;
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
   private String model;

   public String createTranscription(MultipartFile file) {
       TranscriptResponseDto responseDto =
               openAIClient.createTranscription(file, model);
       return responseDto.getText();
   }

}
