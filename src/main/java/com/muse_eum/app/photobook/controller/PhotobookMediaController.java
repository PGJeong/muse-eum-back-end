package com.muse_eum.app.photobook.controller;

import com.muse_eum.app.auth.jwt.CustomUserDetails;
import com.muse_eum.app.common.entity.BaseResponse;
import com.muse_eum.app.photobook.dto.in.LivePhotoRequestDto;
import com.muse_eum.app.photobook.dto.in.RecordingRequestDto;
import com.muse_eum.app.photobook.dto.in.SmilePhotoRequestDto;
import com.muse_eum.app.photobook.vo.out.LivePhotoListResponseVo;
import com.muse_eum.app.photobook.vo.out.LivePhotoResponseVo;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public interface PhotobookMediaController {
    BaseResponse<Void> createLivePhoto(CustomUserDetails userDetails, LivePhotoRequestDto requestDto);

    BaseResponse<Void> createSmilePhoto(CustomUserDetails userDetails, SmilePhotoRequestDto requestDto);

    BaseResponse<Void> createVideoRecording(CustomUserDetails userDetails, Long photobookId, RecordingRequestDto requestDto);

    BaseResponse<LivePhotoListResponseVo> getLivePhotoByArtist(
            CustomUserDetails userDetails, Long photobookId, String artistUuid);
}
