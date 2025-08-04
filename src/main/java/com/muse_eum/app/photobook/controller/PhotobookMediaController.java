package com.muse_eum.app.photobook.controller;

import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.photobook.dto.in.LivePhotoRequestDto;
import org.springframework.stereotype.Controller;

@Controller
public interface PhotobookMediaController {
    BaseResponse<Void> createLivePhoto(String uuid, LivePhotoRequestDto requestDto);

}
