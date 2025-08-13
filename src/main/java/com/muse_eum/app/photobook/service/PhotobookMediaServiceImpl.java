package com.muse_eum.app.photobook.service;

import com.muse_eum.app.common.domain.LivePhoto;
import com.muse_eum.app.common.domain.Photobook;
import com.muse_eum.app.common.domain.SmileDetectionFinal;
import com.muse_eum.app.common.domain.SmileDetectionSelect;
import com.muse_eum.app.common.domain.VideoRecording;
import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.enums.ImageType;
import com.muse_eum.app.common.exception.BaseException;
import com.muse_eum.app.photobook.dto.in.LivePhotoRequestDto;
import com.muse_eum.app.photobook.dto.in.PhotobookUpdateRequestDto;
import com.muse_eum.app.photobook.dto.in.RecordingRequestDto;
import com.muse_eum.app.photobook.dto.in.SmileDetectionSelectRequestDto;
import com.muse_eum.app.photobook.dto.in.SmileDetectionFinalReqeustDto;
import com.muse_eum.app.photobook.dto.in.SmileDetectionFinalUpdateDto;
import com.muse_eum.app.photobook.dto.out.LivePhotoResponseDto;
import com.muse_eum.app.photobook.dto.out.SmileDetectionFinalResponseDto;
import com.muse_eum.app.photobook.dto.out.SmilePhotoResponseDto;
import com.muse_eum.app.photobook.dto.out.VideoRecordingResponseDto;
import com.muse_eum.app.photobook.repository.LivePhotoRepository;
import com.muse_eum.app.photobook.repository.PhotobookRepository;
import com.muse_eum.app.photobook.repository.PhotobookRepositoryCustom;
import com.muse_eum.app.photobook.repository.SmileDetectionSelectRepository;
import com.muse_eum.app.photobook.repository.SmileDetectionFinalRepository;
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
    private final SmileDetectionSelectRepository smileDetectionSelectRepository;
    private final VideoRecordingRepository videoRecordingRepository;
    private final SmileDetectionFinalRepository smileDetectionFinalRepository;
    private final PhotobookRepositoryCustom photobookRepositoryCustom;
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

    @Override
    @Transactional
    public void createSmileImage(SmileDetectionSelectRequestDto requestDto, String uuid) {
        Photobook photobook = photobookRepository.findById(requestDto.getPhotobookId())
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_PHOTOBOOK));
        if (!photobook.getFanUuid().equals(uuid)) {
            throw new BaseException(BaseResponseStatus.NO_PHOTOBOOK_AUTHORITY);
        }
        if (!smileDetectionFinalRepository.existsByArtistUuidAndPhotobookId(requestDto.getArtistUuid(),
                requestDto.getPhotobookId())) {
            SmileDetectionFinalReqeustDto dto = SmileDetectionFinalReqeustDto.toDto(requestDto.getArtistUuid(),
                    requestDto.getPhotobookId());
            smileDetectionFinalRepository.save(dto.toEntity());
        }
        if (smileDetectionSelectRepository.countByPhotobookIdAndArtistUuid(
                requestDto.getPhotobookId(), requestDto.getArtistUuid()) == 8) {
            throw new BaseException(BaseResponseStatus.DUPLICATED_SMILE_PHOTO);
        }
        try {
            String imageUrl = s3Uploader.upload(requestDto.getImage(), IMAGE_UPLOAD_DIR);
            smileDetectionSelectRepository.save(requestDto.toEntity(imageUrl));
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
            log.info("videoUrl: {}",videoUrl);
            Double duration = s3Uploader.getVideoDurationFromMultipart(requestDto.getVideo());
            log.info("duration: {}",duration);
            Long size = requestDto.getVideo().getSize();
            log.info("size: {}",size);
            videoRecordingRepository.save(
                    requestDto.toEntity(videoUrl, duration, size, photobook));
        } catch (IOException e) {
            throw new BaseException(BaseResponseStatus.S3_UPLOAD_FAILED);
        }
    }

    @Override
    public List<LivePhotoResponseDto> getLivePhotoList(String uuid, Long photobookId, String artistUuid) {
        Photobook photobook = photobookRepository.findById(photobookId)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_PHOTOBOOK));
        if (!photobook.getFanUuid().equals(uuid)) {
            throw new BaseException(BaseResponseStatus.NO_PHOTOBOOK_AUTHORITY);
        }
        return photobookRepositoryCustom.findLivePhotos(photobookId, artistUuid)
                .stream().toList();
    }

    @Override
    @Transactional
    public void deleteLivePhoto(Long photobookId, Long livePhotoId, String uuid) {
        Photobook photobook = photobookRepository.findById(photobookId)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_PHOTOBOOK));
        if (!photobook.getFanUuid().equals(uuid)) {
            throw new BaseException(BaseResponseStatus.NO_PHOTOBOOK_AUTHORITY);
        }
        LivePhoto livePhoto = livePhotoRepository.findById(livePhotoId).orElseThrow(
                () -> new BaseException(BaseResponseStatus.NO_EXIST_MEDIA));
        s3Uploader.delete(livePhoto.getImageUrl());
        livePhotoRepository.delete(livePhoto);
    }

    @Override
    public boolean getSmileDetectionSelected(Long photobookId, String uuid) {
        Photobook photobook = photobookRepository.findById(photobookId)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_PHOTOBOOK));
        if (!photobook.getFanUuid().equals(uuid)) {
            throw new BaseException(BaseResponseStatus.NO_PHOTOBOOK_AUTHORITY);
        }
        return photobook.getIsSelected();
    }

    @Override
    public boolean updateSmileDetectionSelected(Long photobookId, String uuid) {
        Photobook photobook = photobookRepository.findById(photobookId)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_PHOTOBOOK));
        if (!photobook.getFanUuid().equals(uuid)) {
            throw new BaseException(BaseResponseStatus.NO_PHOTOBOOK_AUTHORITY);
        }
        PhotobookUpdateRequestDto requestDto = PhotobookUpdateRequestDto.toDto(photobook);
        Photobook newPhotobook = photobookRepository.save(requestDto.updateSelected());
        return newPhotobook.getIsSelected();
    }

    @Override
    public SmilePhotoResponseDto getSmileDetectionByEight(Long photobookId, String uuid, String artistUuid) {
        Photobook photobook = photobookRepository.findById(photobookId)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_PHOTOBOOK));
        if (!photobook.getFanUuid().equals(uuid)) {
            throw new BaseException(BaseResponseStatus.NO_PHOTOBOOK_AUTHORITY);
        }
        List<String> imageUrl = smileDetectionSelectRepository.findAllByArtistUuidAndPhotobookId(artistUuid,
                        photobookId)
                .stream().map(SmileDetectionSelect::getImageUrl).toList();

        return SmilePhotoResponseDto.toDto(imageUrl, photobookId, artistUuid);
    }

    @Override
    public void createSmileDetectionFinal(String uuid, SmileDetectionSelectRequestDto requestDto) {
        Photobook photobook = photobookRepository.findById(requestDto.getPhotobookId())
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_PHOTOBOOK));
        if (!photobook.getFanUuid().equals(uuid)) {
            throw new BaseException(BaseResponseStatus.NO_PHOTOBOOK_AUTHORITY);
        }
        SmileDetectionFinal smileDetectionFinal = smileDetectionFinalRepository.findByArtistUuidAndPhotobookId(
                requestDto.getArtistUuid(), requestDto.getPhotobookId()).orElseThrow(
                () -> new BaseException(BaseResponseStatus.NO_EXIST_MEDIA));
        SmileDetectionFinalUpdateDto dto = SmileDetectionFinalUpdateDto.toDto(smileDetectionFinal);
        try {
            String imageUrl = s3Uploader.upload(requestDto.getImage(), IMAGE_UPLOAD_DIR);
            SmileDetectionFinal newSmileDetectionFinal = dto.updateImageUrl(imageUrl);
            smileDetectionFinalRepository.save(newSmileDetectionFinal);
        } catch (IOException e) {
            throw new BaseException(BaseResponseStatus.S3_UPLOAD_FAILED);
        }

    }

    @Override
    public List<SmileDetectionFinalResponseDto> getSmileDetectionFinal(Long photobookId, String artist, String uuid) {
        Photobook photobook = photobookRepository.findById(photobookId)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_PHOTOBOOK));
        if (!photobook.getFanUuid().equals(uuid)) {
            throw new BaseException(BaseResponseStatus.NO_PHOTOBOOK_AUTHORITY);
        }

        return photobookRepositoryCustom.findSmileFinalPhoto(photobookId, artist);
    }

    @Override
    public List<VideoRecordingResponseDto> getVideoRecording(Long photobookId, String uuid, String artist) {
        Photobook photobook = photobookRepository.findById(photobookId)
                .orElseThrow(() -> new BaseException(BaseResponseStatus.NO_EXIST_PHOTOBOOK));
        if (!photobook.getFanUuid().equals(uuid)) {
            throw new BaseException(BaseResponseStatus.NO_PHOTOBOOK_AUTHORITY);
        }
        List<VideoRecording> recordings;
        if (artist != null && !artist.isBlank()) {
            VideoRecording videoRecording = videoRecordingRepository.findByPhotobookIdAndArtistUuid(
                    photobookId, artist).orElseThrow(
                    () -> new BaseException(BaseResponseStatus.NO_EXIST_VIDEO_RECORDING));
            recordings = List.of(videoRecording);
        } else {
            recordings = videoRecordingRepository.findByPhotobookId(photobookId);
        }

        return recordings.stream().map(VideoRecordingResponseDto::toDto).toList();
    }
}
