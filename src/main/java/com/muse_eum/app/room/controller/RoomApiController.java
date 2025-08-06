package com.muse_eum.app.room.controller;

import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.common.WebClient.openvidu.dto.ConnectionObjectDto;
import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.room.dto.SessionResponseDto;
import com.muse_eum.app.room.dto.response.WaitingRoomResponseDto;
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

    @Operation(summary = "대기실 생성")
    @PostMapping("/waiting-room/events/{eventId}")
    public BaseResponse<WaitingRoomResponseDto> registWaitingRoom(
            @PathVariable Long eventId,
            @AuthenticationPrincipal CustomUserDetails user) {
        String managerUuid = user.getUuid();
        WaitingRoomResponseDto response = roomService.createWaitingRoom(eventId, managerUuid);
        return new BaseResponse<>(response);
    }

    @Operation(summary = "영상통화 세션 connection 토큰 발급 (아티스트)")
    @GetMapping("/events/{eventId}")
    public BaseResponse<ConnectionObjectDto> getRoomByEventId(
            @PathVariable Long eventId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        String artistUuid = user.getUuid();
        ConnectionObjectDto connection = roomService.createArtistConnectionToken(eventId, artistUuid);
        return new BaseResponse<>(connection);
    }

    @Operation(summary = "영상통화 세션 connection 토큰 발급 (팬)")
    // 요청 eventId, artistUuid로 받을지, roomId로 받을지 고민..
    @GetMapping("/events/{eventId}/artists/{artistUuid}")
    public BaseResponse<ConnectionObjectDto> getRoomConnectionWithFan(
            @PathVariable Long eventId,
            @PathVariable String artistUuid,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        String fanUuid = user.getUuid();
        ConnectionObjectDto connection = roomService.createFanConnectionToken(eventId, artistUuid, fanUuid);
        return new BaseResponse<>(connection);
    }


    @Operation(summary = "팬 대기실 입장 토큰 발행 ")
    @PostMapping("/waiting-room/events/{eventId}/fans")
    public BaseResponse<ConnectionObjectDto> enterWaitingRoom(@PathVariable Long eventId,
                                            @AuthenticationPrincipal CustomUserDetails user) {

        String fanUuid = user.getUuid();
        ConnectionObjectDto connection = roomService.createFanConnectionTokenInWaitingroom(eventId, fanUuid);

        return new BaseResponse<>(connection);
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

//    @Operation(summary = "아티스트 세션 입장 (팬)")
//    @GetMapping("/{roomId}")
//    public BaseResponse<?> enterArtistRoom(@PathVariable String roomId,
//                                           @AuthenticationPrincipal UserDetails user) {
//        Map<String, Object> status = Map.of(
//                "currentStatus", "IN_SESSION",
//                "currentMeeting", "waitingroom_id",
//                "currentArtistUuid", "asfeaffsf",
//                "currentArtistName", "유진",
//                "sessionStartTime", "2025-05-01 12:00:00",
//                "nextArtistUuid", "uuid",
//                "nextArtistName", "태희"
//        );
//        return new BaseResponse<>(Map.of("status", status));
//    }

    @Operation(summary = "영상 통화 세션 종료(매니저) ")
    @DeleteMapping("/events/{eventId}")
    public BaseResponse<?> closeRoom(@PathVariable Long eventId,
                                     @AuthenticationPrincipal CustomUserDetails user) {
       String managerUuid = user.getUuid();
       roomService.CloseEventSession(eventId, managerUuid);
       return new BaseResponse<>(BaseResponseStatus.SUCCESS);
    }

    @Operation(summary = "행사 대기실 세션 종료 (매니저)")
    @DeleteMapping("/waiting-room/events/{eventId}")
    public BaseResponse<?> closeWaitingRoom(@PathVariable Long eventId,
                                     @AuthenticationPrincipal CustomUserDetails user) {
        String managerUuid = user.getUuid();
        roomService.CloseWaitingRoomSession(eventId, managerUuid);
        return new BaseResponse<>(BaseResponseStatus.SUCCESS);
    }
}
