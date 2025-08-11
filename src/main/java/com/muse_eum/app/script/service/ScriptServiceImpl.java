package com.muse_eum.app.script.service;

import com.muse_eum.app.auth.dto.ArtistInfoDto;
import com.muse_eum.app.auth.dto.ArtistListResponseDto;
import com.muse_eum.app.auth.service.AuthService;
import com.muse_eum.app.common.domain.Event;
import com.muse_eum.app.common.domain.EventArtist;
import com.muse_eum.app.common.domain.Script;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.exception.BaseException;
import com.muse_eum.app.common.repository.EventArtistRepository;
import com.muse_eum.app.event.repository.EventRepository;
import com.muse_eum.app.script.dto.in.ScriptRequestDto;
import com.muse_eum.app.script.dto.in.ScriptUpdateDto;
import com.muse_eum.app.script.dto.out.ScriptListResponseDto;
import com.muse_eum.app.script.dto.out.ScriptResponseDto;
import com.muse_eum.app.script.repository.ScriptRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScriptServiceImpl implements ScriptService {

    private final ScriptRepository scriptRepository;
    private final EventRepository eventRepository;
    private final AuthService authService;
    private final EventArtistRepository eventArtistRepository;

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
        return authService.inquiryArtist(artistUuids);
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
}
