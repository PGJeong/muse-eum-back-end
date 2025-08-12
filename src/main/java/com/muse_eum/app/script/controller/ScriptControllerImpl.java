package com.muse_eum.app.script.controller;

import com.muse_eum.app.auth.dto.ArtistInfoDto;
import com.muse_eum.app.auth.dto.ArtistListResponseDto;
import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.auth.service.AuthService;
import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.script.dto.in.ScriptUpdateDto;
import com.muse_eum.app.script.dto.out.GroupImageResponseDto;
import com.muse_eum.app.script.dto.out.ScriptListResponseDto;
import com.muse_eum.app.script.dto.out.ScriptResponseDto;
import com.muse_eum.app.script.service.ScriptService;
import com.muse_eum.app.script.vo.out.ScriptListResponseVo;
import com.muse_eum.app.script.vo.out.ScriptResponseVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import software.amazon.awssdk.services.s3.endpoints.internal.Value.Bool;


@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/v1/events")
@Tag(name = "Script API", description = "대본 관련 API")
public class ScriptControllerImpl implements ScriptController {

    private final ScriptService scriptService;
    private final AuthService authService;

    @Override
    @Operation(summary = "대본 생성 ")
    @PreAuthorize("hasAnyRole('FAN')")
    @PostMapping("/{eventId}/scripts/artists/{artistsUuid}")
    public BaseResponse<Void> createScript(
            @PathVariable Long eventId,
            @PathVariable String artistsUuid,
            @AuthenticationPrincipal CustomUserDetails user) {
        scriptService.createScript(eventId, artistsUuid, user.getUuid());
        return new BaseResponse<>();
    }

    @Override
    @Operation(summary = "대본 수정")
    @PreAuthorize("hasAnyRole('FAN')")
    @PutMapping("/{eventId}/scripts")
    public BaseResponse<Void> updateScript(
            @PathVariable Long eventId,
            @RequestBody ScriptUpdateDto requestDto,
            @AuthenticationPrincipal CustomUserDetails user) {
        scriptService.updateScript(eventId, requestDto, user.getUuid());
        return new BaseResponse<>();
    }


    @Override
    @Operation(summary = "아티스트별 대본 존재여부 조회")
    @PreAuthorize("hasAnyRole('FAN')")
    @GetMapping("/{eventId}/scripts/artists/{artistUuid}/exist")
    public BaseResponse<Boolean> getScriptExist(
            @PathVariable Long eventId,
            @PathVariable String artistUuid,
            @AuthenticationPrincipal CustomUserDetails user) {

        return new BaseResponse<>(scriptService.getScriptExist(eventId, artistUuid, user.getUuid()));
    }

    @Override
    @Operation(summary = "대본 목록 조회")
    @PreAuthorize("hasAnyRole('FAN')")
    @GetMapping("/{eventId}/scripts")
    public BaseResponse<ScriptListResponseVo> getScriptList(
            @PathVariable Long eventId,
            @AuthenticationPrincipal CustomUserDetails user) {
        ScriptListResponseDto dto = scriptService.getScriptList(eventId, user.getUuid());
        List<ScriptResponseVo> vos = dto.getScripts().stream().map(ScriptResponseDto::toVo).toList();
        return new BaseResponse<>(ScriptListResponseVo.toVo(dto.getEventName(), vos));
    }

    @Override
    @Operation(summary = "멤버별로 작성한 대본 조회")
    @PreAuthorize("hasAnyRole('FAN')")
    @GetMapping("/{eventId}/scripts/artists/{artistUuid}")
    public BaseResponse<ScriptResponseVo> getScriptByArtistUuid(
            @PathVariable Long eventId,
            @PathVariable String artistUuid,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        return new BaseResponse<>(scriptService.getScriptByArtistUuid(eventId, artistUuid, user.getUuid()).toVo());
    }

    @Override
    @Operation(summary = "행사 참여 아티스트 이미지")
    @PreAuthorize("hasAnyRole('FAN')")
    @GetMapping("/{eventId}/artists-image")
    public BaseResponse<List<ArtistInfoDto>> getArtistImages(
            @PathVariable Long eventId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        return new BaseResponse<>(scriptService.getArtistImages(eventId, user.getUuid()));
    }


}
