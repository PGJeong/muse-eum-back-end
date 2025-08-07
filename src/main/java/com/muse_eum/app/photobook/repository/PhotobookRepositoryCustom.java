package com.muse_eum.app.photobook.repository;

import com.muse_eum.app.common.domain.Photobook;
import com.muse_eum.app.common.utils.CursorPage;
import com.muse_eum.app.photobook.dto.out.LivePhotoResponseDto;
import com.muse_eum.app.photobook.dto.out.PhotobookResponseDto;
import com.muse_eum.app.photobook.dto.out.SmilePhotoFinalResponseDto;
import com.muse_eum.app.photobook.dto.out.SmilePhotoResponseDto;
import com.muse_eum.app.photobook.vo.out.LivePhotoResponseVo;
import java.util.List;

public interface PhotobookRepositoryCustom {
    List<PhotobookResponseDto> findPhotobooks(String uuid, String keyword);

    List<LivePhotoResponseDto> findLivePhotos(Long photobookId, String artistUuid);

    List<SmilePhotoFinalResponseDto> findSmileFinalPhoto(Long photobookId, String artistUuid);

    CursorPage<PhotobookResponseDto> getPhotobookByPage(
            String keyword,
            String sortBy,
            Long lastId,
            Integer pageSize,
            Integer page
    );
}
