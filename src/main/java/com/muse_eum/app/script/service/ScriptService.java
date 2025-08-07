package com.muse_eum.app.script.service;

import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.script.dto.in.ScriptUpdateRequestDto;

public interface ScriptService {
    void createScript(Long eventId, String artistUuid, String fanUuid);

    void updateScript(Long eventId, ScriptUpdateRequestDto requestDto, String fanUuid);
}
