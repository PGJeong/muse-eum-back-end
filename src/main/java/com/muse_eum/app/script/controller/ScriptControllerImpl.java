package com.muse_eum.app.script.controller;

import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.script.dto.in.ScriptUpdateRequestDto;
import com.muse_eum.app.script.service.ScriptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/v1/events/{eventId}/scripts")
@Tag(name = "Event API", description = "이벤트 관련 API")
public class ScriptControllerImpl implements ScriptController {

    private final ScriptService scriptService;

    @Override
    @Operation(summary = "대본 생성 ")
    @PreAuthorize("hasAnyRole('FAN')")
    @PostMapping("/artists/{artistsUuid}")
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
    @PutMapping
    public BaseResponse<Void> updateScript(
            @PathVariable Long eventId,
            @RequestBody ScriptUpdateRequestDto requestDto,
            @AuthenticationPrincipal CustomUserDetails user) {
        return new BaseResponse<>();
    }

    @Override
    @Operation(summary = "대본 목록 조회")
    @PreAuthorize("hasAnyRole('FAN')")
    @GetMapping
    public BaseResponse<?> getScriptList(
            @PathVariable Long eventId,
            @RequestParam String artists,
            @AuthenticationPrincipal CustomUserDetails user) {

        List<Map<String, Object>> scripts = List.of(
                Map.of("artistUuid", "wkejhkdh", "artistName", "태희", "content", "헤어지자고 너 누군데"),
                Map.of("artistUuid", "wkejhkdh", "artistName", "유진", "content", "헤어지자고 나 예쁜데"),
                Map.of("artistUuid", "wkejhkdh", "artistName", "가람", "content", "헤어지자고 난데")
        );

        return new BaseResponse<>(Map.of(
                "eventName", "태희의 애착 인형 미니1집 팬사인회",
                "scripts", scripts
        ));
    }

    @Override
    @Operation(summary = "멤버별로 작성한 대본 조회")
    @PreAuthorize("hasAnyRole('FAN')")
    @GetMapping("/artists/{artistUuid}")
    public BaseResponse<?> getScriptByArtistUuid(
            @PathVariable Long eventId,
            @PathVariable String artistUuid,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        Map<String, Object> script = Map.of(
                "artistUuid", "qjerlk23j",
                "artistName", "태희",
                "content", "태희 너무 예뻐요~~ 헤어지자고? 나 오늘 완전 예쁜데 해주세요~~"
        );
        return new BaseResponse<>(Map.of("script", script));
    }


}
