package com.muse_eum.app.photobook.repository;

import com.muse_eum.app.common.domain.Photobook;
import com.muse_eum.app.photobook.dto.out.PhotobookResponseDto;
import java.util.List;

public interface PhotobookRepositoryCustom {
    public List<PhotobookResponseDto> findPhotobooks(String uuid, String keyword);
}
