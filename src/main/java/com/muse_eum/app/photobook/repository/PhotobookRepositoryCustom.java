package com.muse_eum.app.photobook.repository;

import com.muse_eum.app.common.domain.Photobook;
import com.muse_eum.app.photobook.dto.out.LivePhotoResponseDto;
import com.muse_eum.app.photobook.dto.out.PhotobookResponseDto;
import com.muse_eum.app.photobook.vo.out.LivePhotoResponseVo;
import java.util.List;

public interface PhotobookRepositoryCustom {
    List<PhotobookResponseDto> findPhotobooks(String uuid, String keyword);
    List<LivePhotoResponseDto> findLivePhotos(String uuid, Long photobookId);
    List<LivePhotoResponseDto> findLivePhotoListByArtist(String uuid, Long photobookId, String artistUuid);
}
