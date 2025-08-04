package com.muse_eum.app.photobook.service;

import com.muse_eum.app.common.domain.Photobook;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.enums.ImageType;
import com.muse_eum.app.common.exception.BaseException;
import com.muse_eum.app.photobook.dto.in.LivePhotoRequestDto;
import com.muse_eum.app.photobook.repository.LivePhotoRepository;
import com.muse_eum.app.photobook.repository.PhotobookRepository;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PhotobookMediaServiceImpl implements PhotobookMediaService {
    private final S3Uploader s3Uploader;
    private final PhotobookRepository photobookRepository;
    private final LivePhotoRepository livePhotoRepository;
    private static final String IMAGE_UPLOAD_DIR = "photobooks/images";
    private static final String VIDEO_UPLOAD_DIR = "photobooks/videos";

    @Override
    public void createLiveImages(LivePhotoRequestDto requestDto, String uuid) {
        Photobook photobook = photobookRepository.findById(requestDto.getPhotobookId())
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_PHOTOBOOK));

        if (!photobook.getFanUuid().equals(uuid)) {
            throw new BaseException(BaseResponseStatus.NO_PHOTOBOOK_AUTHORITY);
        }
        try {
            String imageUrl = s3Uploader.upload(requestDto.getImage(), IMAGE_UPLOAD_DIR);
            String type = s3Uploader.getImageType(requestDto.getImage());
            ImageType imageType = null;
            if (type.equals("IMAGE")) {
                imageType = ImageType.IMAGE;
            } else if (type.equals("GIF")) {
                imageType = ImageType.GIF;
            }
            livePhotoRepository.save(requestDto.toEntity(imageUrl, imageType));
        } catch (IOException e) {
            throw new BaseException(BaseResponseStatus.S3_UPLOAD_FAILED);
        }
    }
}
