package com.muse_eum.app.room.controller;

import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.room.dto.SessionResponseDto;
import com.muse_eum.app.room.service.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/v1/rooms")
public class RoomApiController {

    private final RoomService roomService;

    @Operation(summary = "영상통화 세션 생성 (매니저)")
    @PostMapping("/events/{eventId}")
    public BaseResponse<SessionResponseDto> createRoom(
            @PathVariable Long eventId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        String managerUuid = user.getUuid();
        SessionResponseDto response = roomService.createEventSession(eventId, managerUuid);
        return new BaseResponse<>(response);

    }

    @Operation(summary = "영상통화 세션 connection 토큰 발급 (아티스트)")
    @GetMapping("/events/{eventId}")
    public BaseResponse<String> getRoomByEventId(
            @PathVariable Long eventId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        String artistUuid = user.getUuid();
        String token = roomService.createArtistConnectionToken(eventId, artistUuid);
        return new BaseResponse<>(token);
    }

    @Operation
    @GetMapping("/events/{eventId}/artists/{artistUuid}")
    public BaseResponse<?> getRoomConnectionWithFan(
            @PathVariable Long eventId,
            @PathVariable String artistUuid,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        String fanUuid = user.getUuid();
//        String token = roomService.createArtistConnectionToken()
        return null; 
    }



    @Operation(summary = "팬 대기실 입장")
    @PostMapping("/waiting-room/events/{eventId}")
    public BaseResponse<?> enterWaitingRoom(@PathVariable Long eventId,
                                            @AuthenticationPrincipal CustomUserDetails user) {

        String fanUuid = user.getUuid();
        

        List<Map<String, Object>> scripts = List.of(
                Map.of("scriptId", 12, "artistName", "태희", "content", "작성한 대본 내용임다.."),
                Map.of("scriptId", 13, "artistName", "유진", "content", "유진 언니 멋잇어요~~"),
                Map.of("scriptId", 14, "artistName", "가람", "content", "헤어지자고 너누군데? 해주세여~~")
        );

        Map<String, Object> status = Map.of(
                "currentStatus", "WAITING_ROOM",
                "nextArtistUuid", "sefjhwekjdf:123jh:23jh1",
                "nextArtistName", "태희",
                "nextRoomId", "다음 영상통화 세션 Id"
        );

        Map<String, Object> data = Map.of(
                "fan_uuid", "sjafhweikhfwj:23412hj:werjk2",
                "fanName", "신영",
                "fanNickname", "영",
                "order", 30,
                "status", status,
                "scripts", scripts,
                "photobookId", 13
        );

        return new BaseResponse<>(data);
    }
    @Operation(summary = "팬 진행 상태 정보 요청")
    @GetMapping("/fans/current-status")
    public BaseResponse<?> getFanStatus(@AuthenticationPrincipal UserDetails user) {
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
        return new BaseResponse<>(Map.of("fanInfo", fanInfo, "fanStatus", fanStatus));
    }

    @Operation(summary = "아티스트 세션 입장 (팬)")
    @GetMapping("/{roomId}")
    public BaseResponse<?> enterArtistRoom(@PathVariable String roomId,
                                           @AuthenticationPrincipal UserDetails user) {
        Map<String, Object> status = Map.of(
                "currentStatus", "IN_SESSION",
                "currentMeeting", "waitingroom_id",
                "currentArtistUuid", "asfeaffsf",
                "currentArtistName", "유진",
                "sessionStartTime", "2025-05-01 12:00:00",
                "nextArtistUuid", "uuid",
                "nextArtistName", "태희"
        );
        return new BaseResponse<>(Map.of("status", status));
    }

    @Operation(summary = "영상통화 종료 (팬 퇴장)")
    @DeleteMapping("/{roomId}")
    public BaseResponse<?> leaveRoom(@PathVariable String roomId,
                                     @AuthenticationPrincipal UserDetails user) {
        Map<String, Object> status = Map.of(
                "currentStatus", "WAITING_ROOM",
                "nextArtistUuid", "sefjhwekjdf:123jh:23jh1",
                "nextArtistName", "유진",
                "nextRoomId", "다음 영상통화 세션 Id"
        );
        return new BaseResponse<>(Map.of("status", status));
    }
}
