package com.muse_eum.app.photobook.service;

import com.muse_eum.app.photobook.dto.in.LivePhotoRequestDto;

public interface PhotobookMediaService {
    void createLiveImages(LivePhotoRequestDto requestDto, String uuid);

}
