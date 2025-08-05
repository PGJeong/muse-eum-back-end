package com.muse_eum.app.photobook.service;

import com.muse_eum.app.common.domain.Photobook;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.enums.ImageType;
import com.muse_eum.app.common.exception.BaseException;
import com.muse_eum.app.photobook.dto.in.LivePhotoRequestDto;
import com.muse_eum.app.photobook.dto.in.RecordingRequestDto;
import com.muse_eum.app.photobook.dto.in.SmilePhotoRequestDto;
import com.muse_eum.app.photobook.dto.in.SmileSelectionReqeustDto;
import com.muse_eum.app.photobook.dto.out.LivePhotoResponseDto;
import com.muse_eum.app.photobook.repository.LivePhotoRepository;
import com.muse_eum.app.photobook.repository.PhotobookRepository;
import com.muse_eum.app.photobook.repository.PhotobookRepositoryCustom;
import com.muse_eum.app.photobook.repository.SmilePhotoRepository;
import com.muse_eum.app.photobook.repository.SmileSelectionRepository;
import com.muse_eum.app.photobook.repository.VideoRecordingRepository;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PhotobookMediaServiceImpl implements PhotobookMediaService {
    private final S3Uploader s3Uploader;
    private final PhotobookRepository photobookRepository;
    private final LivePhotoRepository livePhotoRepository;
    private final SmilePhotoRepository smilePhotoRepository;
    private final VideoRecordingRepository videoRecordingRepository;
    private final SmileSelectionRepository smileSelectionRepository;
    private final PhotobookRepositoryCustom photobookRepositoryCustom;
    private static final String IMAGE_UPLOAD_DIR = "photobooks/image";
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

    @Override
    @Transactional
    public void createSmileImage(SmilePhotoRequestDto requestDto, String uuid) {
        Photobook photobook = photobookRepository.findById(requestDto.getPhotobookId())
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_PHOTOBOOK));
        if (!smileSelectionRepository.existsByArtistUuidAndPhotobookId(requestDto.getArtistUuid(),
                requestDto.getPhotobookId())) {
            smileSelectionRepository.save(SmileSelectionReqeustDto.toEntity(requestDto));
        }
        if (smilePhotoRepository.findAllByArtistUuidAndPhotobookId(requestDto.getArtistUuid(),
                requestDto.getPhotobookId()).size() == 8) {
            throw new BaseException(BaseResponseStatus.DUPLICATED_SMILE_PHOTO);
        }
        if (!photobook.getFanUuid().equals(uuid)) {
            throw new BaseException(BaseResponseStatus.NO_PHOTOBOOK_AUTHORITY);
        }
        try {
            String imageUrl = s3Uploader.upload(requestDto.getImage(), IMAGE_UPLOAD_DIR);
            smilePhotoRepository.save(requestDto.toEntity(imageUrl));
        } catch (IOException e) {
            throw new BaseException(BaseResponseStatus.S3_UPLOAD_FAILED);
        }
    }

    @Override
    public void createRecordingVideo(String uuid, Long photobookId, RecordingRequestDto requestDto) {
        Photobook photobook = photobookRepository.findById(photobookId)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_PHOTOBOOK));
        if (!photobook.getFanUuid().equals(uuid)) {
            throw new BaseException(BaseResponseStatus.NO_PHOTOBOOK_AUTHORITY);
        }
        try {
            String videoUrl = s3Uploader.upload(requestDto.getVideo(), VIDEO_UPLOAD_DIR);
            Double duration = s3Uploader.getVideoDurationFromMultipart(requestDto.getVideo());
            Long size = requestDto.getVideo().getSize();
            videoRecordingRepository.save(
                    requestDto.toEntity(videoUrl, duration, size, photobook));
        } catch (IOException e) {
            throw new BaseException(BaseResponseStatus.S3_UPLOAD_FAILED);
        }
    }

    @Override
    public List<LivePhotoResponseDto> getLivePhotoList(String uuid, Long photobookId) {
        Photobook photobook = photobookRepository.findById(photobookId)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_PHOTOBOOK));
        if (!photobook.getFanUuid().equals(uuid)) {
            throw new BaseException(BaseResponseStatus.NO_PHOTOBOOK_AUTHORITY);
        }
        return photobookRepositoryCustom.findLivePhotos(uuid, photobookId)
                .stream().toList();
    }

    @Override
    public List<LivePhotoResponseDto> getLivePhotoListByArtist(String uuid, Long photobookId, String artistUuid) {
        Photobook photobook = photobookRepository.findById(photobookId)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_PHOTOBOOK));
        if (!photobook.getFanUuid().equals(uuid)) {
            throw new BaseException(BaseResponseStatus.NO_PHOTOBOOK_AUTHORITY);
        }
        return photobookRepositoryCustom.findLivePhotoListByArtist(uuid, photobookId, artistUuid)
                .stream().toList();
    }


}
