package com.muse_eum.app.photobook.controller;

import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.photobook.dto.in.LivePhotoRequestDto;
import com.muse_eum.app.photobook.dto.in.RecordingRequestDto;
import com.muse_eum.app.photobook.dto.in.SmilePhotoRequestDto;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@Controller
public interface PhotobookMediaController {
    BaseResponse<Void> createLivePhoto(String uuid, LivePhotoRequestDto requestDto);
    BaseResponse<Void> createSmilePhoto(String uuid, SmilePhotoRequestDto requestDto);
    BaseResponse<Void> createVideoRecording(String uuid, Long photobookId, RecordingRequestDto requestDto);
}
