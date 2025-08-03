package com.muse_eum.app.photobook.controller;

import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.photobook.dto.in.PhotobookCreateRequestDto;
import com.muse_eum.app.photobook.dto.out.PhotobookResponseDto;
import com.muse_eum.app.photobook.vo.out.PhotobookResponseVo;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public interface PhotobookController {
     public BaseResponse<Long> createPhotobook(Long id, String uuid);
    public BaseResponse<PhotobookResponseVo> getPhotobookList(String keyword, String uuid);
}
