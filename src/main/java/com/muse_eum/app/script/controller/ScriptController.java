package com.muse_eum.app.script.controller;

import com.muse_eum.app.auth.dto.ArtistInfoDto;
import com.muse_eum.app.auth.dto.ArtistListResponseDto;
import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.script.dto.in.ScriptUpdateDto;
import com.muse_eum.app.script.dto.out.GroupImageResponseDto;
import com.muse_eum.app.script.dto.out.ScriptResponseDto;
import com.muse_eum.app.script.vo.out.ScriptListResponseVo;
import com.muse_eum.app.script.vo.out.ScriptResponseVo;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;

public interface ScriptController {

    BaseResponse<Void> createScript(Long eventId, String artistUuid, CustomUserDetails user);

    BaseResponse<Void> updateScript(Long eventId, ScriptUpdateDto requestDto, CustomUserDetails user);

    BaseResponse<ScriptListResponseVo> getScriptList(Long eventId, CustomUserDetails user);

    BaseResponse<ScriptResponseVo> getScriptByArtistUuid(Long eventId, String artistUuid, CustomUserDetails user);

    BaseResponse<List<ArtistInfoDto>> getArtistImages(Long eventId, CustomUserDetails user);

    BaseResponse<Boolean> getScriptExist(Long eventId, String artistUuid, CustomUserDetails user);
}
