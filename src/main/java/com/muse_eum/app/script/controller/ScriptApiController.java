package com.muse_eum.app.script.controller;

import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;


@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/v1/events/{eventId}/scripts")
public class ScriptApiController {

    @Operation(summary = "대본 생성 ")
    @GetMapping("/{scriptId}")
    public BaseResponse<?> searchScriptList(
            @PathVariable Long eventId
            , @PathVariable Long scriptId
            , @AuthenticationPrincipal UserDetails user) {
        return new BaseResponse<>();
    }

    @Operation(summary = "대본 수정")
    @PutMapping("/{scriptId}")
    public BaseResponse<?> updateScript(
            @PathVariable Long eventId,
            @PathVariable Long scriptId,
//            @RequestBody 수정할 대본 내용 dto 필요
            @AuthenticationPrincipal UserDetails user) {
        // 대본 수정 로직
        return new BaseResponse<>(BaseResponseStatus.CREATED);
    }

    @Operation(summary = "대본 목록 조회 요청 ")
    @GetMapping("")
    public BaseResponse<?> searchScriptList(
            @RequestParam String artists,
            @AuthenticationPrincipal UserDetails user) {

        String scripts = """
                {
                	"eventName" : "태희의 애착 인형 미니1집 팬사인회",
                	"scripts": [
                		{
                	   "artistUuid": "wkejhkdh",\s
                	   "artistName": "태희"
                	   "content" : "헤어지자고 너 누군데 "
                		},\s
                		{
                	   "eventName" : "string",
                	   "artistUuid": "wkejhkdh",\s
                	   "artistName": "유진"
                	   "content" : "헤어지자고 나 예쁜데"
                		}, {
                	   "eventName" : "string",
                	   "artistUuid": "wkejhkdh",\s
                	   "artistName": "가람"
                	   "content" : "헤어지자고 난데"
                		}
                	]
                }
                """;
        return new BaseResponse<>(scripts);
    }



}
