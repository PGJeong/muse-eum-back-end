package com.muse_eum.app.script.service;

import com.muse_eum.app.common.domain.Script;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.exception.BaseException;
import com.muse_eum.app.script.dto.in.ScriptRequestDto;
import com.muse_eum.app.script.dto.in.ScriptUpdateRequestDto;
import com.muse_eum.app.script.repository.ScriptRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScriptServiceImpl implements ScriptService {

    private final ScriptRepository scriptRepository;

    @Override
    public void createScript(Long eventId, String artistUuid, String fanUuid) {
        ScriptRequestDto requestDto = ScriptRequestDto.toDto(eventId, artistUuid, fanUuid);
        scriptRepository.save(requestDto.toEntity());
    }

    @Override
    public void updateScript(Long eventId, ScriptUpdateRequestDto requestDto, String fanUuid) {
        Script script = scriptRepository.findByEventIdAndArtistUuid(eventId, requestDto.getArtistUuid())
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_SCRIPT));

    }
}
