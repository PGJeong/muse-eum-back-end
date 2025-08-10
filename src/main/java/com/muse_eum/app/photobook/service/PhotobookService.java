package com.muse_eum.app.photobook.service;

import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.common.utils.CursorPage;
import com.muse_eum.app.photobook.dto.out.PhotobookResponseDto;
import com.muse_eum.app.photobook.vo.out.PhotobookResponseVo;
import java.util.List;

public interface PhotobookService {
    void createPhotobook(Long eventId, String uuid, String imageUrl);

    List<PhotobookResponseDto> getPhotobookList(String uuid, String keyword);

    CursorPage<PhotobookResponseDto> getPhotobookByPage(
            String uuid,
            String keyword,
            String sortBy,
            Long lastId,
            Integer pageSize,
            Integer pageNo
    );

    Long getPhotobookByEventId(Long eventId);
}