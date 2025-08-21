package com.muse_eum.app.script.service;

import com.muse_eum.app.auth.dto.out.ArtistInfoDto;
import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.auth.service.AuthService;
import com.muse_eum.app.common.domain.ConversationRecord;
import com.muse_eum.app.common.domain.Event;
import com.muse_eum.app.common.domain.EventArtist;
import com.muse_eum.app.common.domain.Script;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.exception.BaseException;
import com.muse_eum.app.common.repository.EventArtistRepository;
import com.muse_eum.app.event.repository.EventRepository;
import com.muse_eum.app.script.dto.in.ScriptChatRequestDto;
import com.muse_eum.app.script.dto.in.ScriptRequestDto;
import com.muse_eum.app.script.dto.in.ScriptUpdateDto;
import com.muse_eum.app.script.dto.out.ScriptListResponseDto;
import com.muse_eum.app.script.dto.out.ScriptResponseDto;
import com.muse_eum.app.script.repository.ScriptRepository;
import com.muse_eum.app.stt.repository.ConversationRecordRepository;
import com.muse_eum.app.stt.service.OpenAIClientService;
import com.muse_eum.app.stt.utils.GptResponseSanitizer;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScriptServiceImpl implements ScriptService {

    private final AuthService authService;
    private final OpenAIClientService openAIClientService;

    private final ScriptRepository scriptRepository;
    private final EventRepository eventRepository;
    private final EventArtistRepository eventArtistRepository;
    private final ConversationRecordRepository conversationRecordRepository;

    @Override
    public void createScript(Long eventId, String artistUuid, String fanUuid) {
        ScriptRequestDto requestDto = ScriptRequestDto.toDto(eventId, artistUuid, fanUuid);
        scriptRepository.save(requestDto.toEntity());
    }

    @Override
    public void updateScript(Long eventId, ScriptUpdateDto requestDto, String fanUuid) {
        Script script = scriptRepository.findByEventIdAndArtistUuid(eventId, requestDto.getArtistUuid())
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_SCRIPT));
        if (!script.getFanUuid().equals(fanUuid)) {
            throw new BaseException(BaseResponseStatus.NO_ACCESS_AUTHORITY);
        }
        Script newScript = requestDto.toUpdate(script);
        scriptRepository.save(newScript);
    }

    @Override
    public ScriptListResponseDto getScriptList(Long eventId, String fanUuid) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_EVENT));
        List<Script> scripts = scriptRepository.findByEventId(eventId);
        List<ScriptResponseDto> dto = scripts.stream().map(ScriptResponseDto::toDto).toList();
        return ScriptListResponseDto.toDto(event.getName(), dto);
    }

    @Override
    public ScriptResponseDto getScriptByArtistUuid(Long eventId, String artistUuid, String fanUuid) {
        Script script = scriptRepository.findByEventIdAndArtistUuid(eventId, artistUuid)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_SCRIPT));
        return ScriptResponseDto.toDto(script);
    }

    @Override
    public List<ArtistInfoDto> getArtistImages(Long eventId, String fanUuid) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_EVENT));
        List<EventArtist> eventArtists = eventArtistRepository.findByEventId(eventId);
        List<String> artistUuids = eventArtists.stream().map(EventArtist::getArtistUuid).toList();
        return authService.inquiryArtists4event(artistUuids);
    }

    @Override
    public boolean getScriptExist(Long eventId, String artistUuid, String fanUuid) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_EVENT));
        List<EventArtist> eventArtists = eventArtistRepository.findByEventId(eventId);
        boolean hasArtist = eventArtists.stream()
                .anyMatch(ea -> ea.getArtistUuid().equals(artistUuid));

        if (!hasArtist) {
            throw new BaseException(BaseResponseStatus.NO_EXIST_ARTIST);
        }
        return scriptRepository.existsByEventIdAndArtistUuid(eventId, artistUuid);
    }

    @Override
    public String callScriptAssistant(CustomUserDetails user, ScriptChatRequestDto request) {
        // 인증된 fan UUID와 요청문 fan UUID 일치여부 검사
        if (!user.getUuid().equals(request.getFanUuid())) {
            throw new BaseException(BaseResponseStatus.NO_ACCESS_AUTHORITY);
        }

        // 대화록 최근 3건 요약 조회
        List<ConversationRecord> records = conversationRecordRepository
                .findTop3ByFanUuidAndArtistUuidOrderByCreatedAtDesc(request.getFanUuid(), request.getArtistUuid());

        // 대화록 최근 3건 요약 요약 텍스트 구성
        String summaries = records.stream()
                .map(ConversationRecord::getSummary) // 스트림 안의 각 요소를 다른 형태로 변환 (ConversationRecord 클래스의 getSummary() 반환값)
                .filter(Objects::nonNull)
                .filter(s -> !s.isBlank())
                .collect(Collectors.joining("\n")); // 문자열들을 \n(줄바꿈)으로 연결해 하나의 큰 문자열로 변환

        // GPT 호출
        String answer = openAIClientService.callScriptAssistant(summaries, request.getQuestion());

        // 답변 문자열을 순수 텍스트 한 줄로 정리 (후처리)
        String response = GptResponseSanitizer.sanitizePlainLine(answer);

        return response;
    }
}
