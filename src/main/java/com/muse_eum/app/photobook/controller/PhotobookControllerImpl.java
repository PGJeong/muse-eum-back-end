package com.muse_eum.app.photobook.controller;

import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.common.utils.CursorPage;
import com.muse_eum.app.photobook.dto.out.PhotobookResponseDto;
import com.muse_eum.app.photobook.service.PhotobookService;
import com.muse_eum.app.photobook.vo.out.PhotobookListResponseVo;
import com.muse_eum.app.photobook.vo.out.PhotobookResponseVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import org.springframework.web.multipart.MultipartFile;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/v1/photobooks")
@Tag(name = "Photobook API", description = "포토북 관련 API")
public class PhotobookControllerImpl implements PhotobookController {

    private final PhotobookService photobookService;

    @Override
    @PreAuthorize("hasAnyRole('FAN')")
    @Operation(summary = "이벤트로 포토북 조회")
    @GetMapping("/events/{eventId}")
    public BaseResponse<Long> getPhotobookByEventId(
            @PathVariable Long eventId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return new BaseResponse<>(photobookService.getPhotobookByEventId(eventId));
    }

    @Override
    @Operation(summary = "포토북 목록 조회")
    @GetMapping
    public BaseResponse<PhotobookListResponseVo> getPhotobookList(
            @RequestParam(required = false) String keyword,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<PhotobookResponseVo> vos = photobookService.getPhotobookList(userDetails.getUuid(), keyword).stream()
                .map(PhotobookResponseDto::toVo).toList();
        return new BaseResponse<>(PhotobookListResponseVo.of(vos));
    }

    @Override
    @Operation(summary = "포토북 최신순, 오래된 순 페이지 조회")
    @GetMapping("/page")
    public BaseResponse<CursorPage<PhotobookResponseVo>> getPhotobookByPage(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam(required = false) String keyword,
            @Parameter(
                    description = "정렬 기준",
                    schema = @Schema(allowableValues = {"latest", "oldest"})
            )
            @RequestParam(defaultValue = "latest", value = "sortBy", required = false) String sortBy,
            @RequestParam(value = "nextCursor", required = false) Long lastId,
            @RequestParam(value = "pageSize", required = false) Integer pageSize,
            @RequestParam(value = "pageNo", required = false) Integer pageNo
    ) {
        CursorPage<PhotobookResponseDto> cursorPage = photobookService.getPhotobookByPage(
                userDetails.getUuid(), keyword, sortBy, lastId, pageSize, pageNo);
        return new BaseResponse<>(
                CursorPage.toCursorPage(cursorPage, cursorPage.getContent().stream()
                        .map(PhotobookResponseDto::toVo).toList())
        );
    }

}
