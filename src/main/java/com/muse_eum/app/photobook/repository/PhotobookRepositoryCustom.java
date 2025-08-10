package com.muse_eum.app.photobook.repository;

import com.muse_eum.app.common.utils.CursorPage;
import com.muse_eum.app.photobook.dto.out.LivePhotoResponseDto;
import com.muse_eum.app.photobook.dto.out.PhotobookResponseDto;
import com.muse_eum.app.photobook.dto.out.SmileDetectionFinalResponseDto;
import java.util.List;

public interface PhotobookRepositoryCustom {
    List<PhotobookResponseDto> findPhotobooks(String uuid, String keyword);

    List<LivePhotoResponseDto> findLivePhotos(Long photobookId, String artistUuid);

    List<SmileDetectionFinalResponseDto> findSmileFinalPhoto(Long photobookId, String artistUuid);

    CursorPage<PhotobookResponseDto> getPhotobookByPage(
            String uuid,
            String keyword,
            String sortBy,
            Long lastId,
            Integer pageSize,
            Integer page
    );
}
