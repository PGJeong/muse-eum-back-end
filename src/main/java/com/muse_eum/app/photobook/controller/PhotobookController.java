package com.muse_eum.app.photobook.controller;

import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.photobook.vo.out.PhotobookListResponseVo;
import org.springframework.stereotype.Controller;

@Controller
public interface PhotobookController {
    BaseResponse<Long> createPhotobook(Long id, String uuid);

    BaseResponse<PhotobookListResponseVo> getPhotobookList(String keyword, String uuid);

}
