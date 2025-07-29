package com.muse_eum.app.script.controller;

import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.script.dto.request.ScriptUpdateRequest;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.parameters.P;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/v1/events/{eventId}/scripts")
public class ScriptApiController {

    @Operation(summary = "대본 생성 ")
    @PostMapping("/artists/{artistsId}")
    public BaseResponse<?> registScript(
            @PathVariable Long eventId,
            @PathVariable String artistUuid,
            @AuthenticationPrincipal UserDetails user) {
        return new BaseResponse<>(BaseResponseStatus.CREATED);
    }

    @Operation(summary = "대본 수정")
    @PutMapping("")
    public BaseResponse<?> updateScript(
            @PathVariable Long eventId,
            @RequestBody ScriptUpdateRequest request,
            @AuthenticationPrincipal UserDetails user) {
        // 대본 수정 로직
        return new BaseResponse<>(BaseResponseStatus.CREATED);
    }

    @Operation(summary = "대본 목록 조회 요청 ")
    @GetMapping("")
    public BaseResponse<?> searchScriptList(
            @PathVariable Long eventId,
            @RequestParam String artists,
            @AuthenticationPrincipal UserDetails user) {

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

    @Operation(summary = "멤버별로 작성한 대본 조회")
    @GetMapping("/artists/{artistUuid}")
    public BaseResponse<?> searchScriptByArtistUuid(
            @PathVariable Long eventId,
            @PathVariable String artistUuid
    ) {
        Map<String, Object> script = Map.of(
                "artistUuid", "qjerlk23j",
                "artistName", "태희",
                "content", "태희 너무 예뻐요~~ 헤어지자고? 나 오늘 완전 예쁜데 해주세요~~"
        );
        return new BaseResponse<>(Map.of("script", script));
    }



}
