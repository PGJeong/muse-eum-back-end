package com.muse_eum.app.script.controller;

import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.script.dto.in.ScriptUpdateRequestDto;

public interface ScriptController {
    //그룹이미지 조회
    BaseResponse<Void> createScript(Long eventId, String artistUuid, CustomUserDetails user);

    BaseResponse<Void> updateScript(Long eventId, ScriptUpdateRequestDto requestDto, CustomUserDetails user);

    BaseResponse<?> getScriptList(Long eventId, String artists, CustomUserDetails user);

    BaseResponse<?> getScriptByArtistUuid(Long eventId, String artistUuid, CustomUserDetails user);
}
