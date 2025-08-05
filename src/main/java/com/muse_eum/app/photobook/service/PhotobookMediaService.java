package com.muse_eum.app.photobook.service;

import com.muse_eum.app.photobook.dto.in.LivePhotoRequestDto;
import com.muse_eum.app.photobook.dto.in.RecordingRequestDto;
import com.muse_eum.app.photobook.dto.in.SmilePhotoRequestDto;
import com.muse_eum.app.photobook.dto.out.LivePhotoResponseDto;
import java.util.List;

public interface PhotobookMediaService {
    void createLiveImages(LivePhotoRequestDto requestDto, String uuid);
    void createSmileImage(SmilePhotoRequestDto requestDto, String uuid);
    void createRecordingVideo(String uuid, Long photobookId, RecordingRequestDto requestDto);
    List<LivePhotoResponseDto> getLivePhotoList(String uuid, Long photobookId);
    List<LivePhotoResponseDto> getLivePhotoListByArtist(String uuid, Long photobookId, String artistUuid);
}
