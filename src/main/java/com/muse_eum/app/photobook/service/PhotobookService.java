package com.muse_eum.app.photobook.service;

import com.muse_eum.app.photobook.dto.out.PhotobookResponseDto;
import com.muse_eum.app.photobook.vo.out.PhotobookResponseVo;
import java.util.List;

public interface PhotobookService {
    Long createPhotobook(Long eventId, String uuid);

    List<PhotobookResponseDto> getPhotobookList(String uuid, String keyword);
}
