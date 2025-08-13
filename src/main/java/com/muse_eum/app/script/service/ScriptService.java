package com.muse_eum.app.script.service;

import com.muse_eum.app.auth.dto.out.ArtistInfoDto;
import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.script.dto.in.ScriptChatRequestDto;
import com.muse_eum.app.script.dto.in.ScriptUpdateDto;
import com.muse_eum.app.script.dto.out.ScriptListResponseDto;
import com.muse_eum.app.script.dto.out.ScriptResponseDto;
import java.util.List;

public interface ScriptService {
    void createScript(Long eventId, String artistUuid, String fanUuid);

    void updateScript(Long eventId, ScriptUpdateDto requestDto, String fanUuid);

    ScriptListResponseDto getScriptList(Long eventId, String fanUuid);

    ScriptResponseDto getScriptByArtistUuid(Long eventId, String artistUuid, String fanUuid);

    List<ArtistInfoDto> getArtistImages(Long eventId, String fanUuid);

    boolean getScriptExist(Long eventId, String artistUuid, String fanUuid);

    String callScriptAssistant(CustomUserDetails user, ScriptChatRequestDto request);
}
