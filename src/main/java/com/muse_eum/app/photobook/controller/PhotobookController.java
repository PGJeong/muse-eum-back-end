package com.muse_eum.app.photobook.controller;

import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.photobook.dto.in.PhotobookCreateRequestDto;
import org.springframework.stereotype.Controller;

@Controller
public interface PhotobookController {
    public BaseResponse<PhotobookCreateRequestDto> createPhotobook();
}
