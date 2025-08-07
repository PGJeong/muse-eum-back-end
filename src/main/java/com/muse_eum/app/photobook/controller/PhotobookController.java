package com.muse_eum.app.photobook.controller;

import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.common.utils.CursorPage;
import com.muse_eum.app.photobook.vo.out.PhotobookListResponseVo;
import com.muse_eum.app.photobook.vo.out.PhotobookResponseVo;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public interface PhotobookController {
    BaseResponse<Long> getPhotobookByEventId(Long id, CustomUserDetails userDetails);

    BaseResponse<PhotobookListResponseVo> getPhotobookList(String keyword, CustomUserDetails userDetails);

    BaseResponse<CursorPage<PhotobookResponseVo>> getPhotobookByPage(
            CustomUserDetails userDetails,
            String keyword,
            String sortBy,
            Long lastId,
            Integer pageSize,
            Integer pageNo);

}
