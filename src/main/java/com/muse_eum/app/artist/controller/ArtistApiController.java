package com.muse_eum.app.artist.controller;

import com.muse_eum.app.common.entity.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/v1/artists")
public class ArtistApiController {
    @Operation(summary = "아티스트 그룹 이미지 조회 (대기실)")
    @GetMapping("/group-image")
    public BaseResponse<?> searchGroupImage() {
        // 그룹 사진 조회 로직
        return new BaseResponse<>(Map.of("groupImg", "test_image.jpeg"));
    }

    @Operation(summary = "다음 순서 팬 정보 조회(아티스트)")
    @GetMapping("/fans/{fanUuid}")
    public BaseResponse<?> searchNextFanInformation(
            @PathVariable String fanUuid,
            @AuthenticationPrincipal UserDetails user
    ) {
        Map<String, Object> fanInfo = Map.of(
                "uuid", "ajoewij:2ewer:32rser",
                "name", "박신영",
                "nickname", "영",
                "language", "ko",
                "prevConversationSummary", "이전 대화 요약본입니다~~ "
        );
        Map<String, Object> fanStatus = Map.of(
                "currentStatus", "WAITING_ROOM",
                "nextArtistUuid", "uuid",
                "nextArtistName", "태희",
                "remainingFans", 10
        );
        Map<String, Object> data = Map.of(
                "fanInfo", fanInfo,
                "fanStatus", fanStatus
        );
        return new BaseResponse<>(data);
    }

    @Operation(summary = "남은 팬 수 조회")
    @GetMapping("/events/{eventId}/remaining-fans")
    public BaseResponse<?> searchNextFanInformation(
            @PathVariable Long eventId,
            @AuthenticationPrincipal UserDetails user
    ) {
        return new BaseResponse<>(Map.of("remainFanCount", 30));
    }
}
