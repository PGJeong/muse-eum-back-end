package com.muse_eum.app.photobook.repository;

import com.muse_eum.app.common.domain.QEvent;
import com.muse_eum.app.common.domain.QLivePhoto;
import com.muse_eum.app.common.domain.QPhotobook;
import com.muse_eum.app.common.domain.QSmileDetectionImage;
import com.muse_eum.app.common.domain.QSmileSelection;
import com.muse_eum.app.common.domain.QUser;
import com.muse_eum.app.photobook.dto.out.LivePhotoResponseDto;
import com.muse_eum.app.photobook.dto.out.PhotobookResponseDto;
import com.muse_eum.app.photobook.dto.out.SmilePhotoFinalResponseDto;
import com.muse_eum.app.photobook.dto.out.SmilePhotoResponseDto;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class PhotobookRepositoryImpl implements PhotobookRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    private static final QPhotobook photobook = QPhotobook.photobook;
    private static final QEvent event = QEvent.event;
    private static final QUser user = QUser.user;
    private static final QLivePhoto livePhoto = QLivePhoto.livePhoto;
    private static final QSmileSelection smileSelection = QSmileSelection.smileSelection;

    @Override
    public List<PhotobookResponseDto> findPhotobooks(String uuid, String keyword) {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(photobook.fanUuid.eq(uuid));
        if (keyword != null && !keyword.isBlank()) {
            booleanBuilder.and(event.name.containsIgnoreCase(keyword));
        }
        return queryFactory
                .select(Projections.constructor(PhotobookResponseDto.class,
                        photobook.id, photobook.eventId, event.name))
                .from(photobook)
                .join(event).on(photobook.eventId.eq(event.id))
                .where(booleanBuilder)
                .fetch();
    }

    @Override
    public List<LivePhotoResponseDto> findLivePhotos(Long photobookId, String artistUuid) {
        BooleanBuilder builder = new BooleanBuilder();
        builder.and(livePhoto.photobookId.eq(photobookId));

        if (artistUuid != null && !artistUuid.isBlank()) {
            builder.and(livePhoto.artistUuid.eq(artistUuid));
        }

        return queryFactory
                .select(Projections.constructor(LivePhotoResponseDto.class,
                        livePhoto.artistUuid, user.name, livePhoto.imageUrl, livePhoto.imageType))
                .from(livePhoto)
                .join(user).on(livePhoto.artistUuid.eq(user.uuid))
                .where(builder)
                .fetch();
    }

    @Override
    public List<SmilePhotoFinalResponseDto> findSmileFinalPhoto(Long photobookId, String artistUuid) {
        BooleanBuilder builder = new BooleanBuilder();
        builder.and(smileSelection.photobookId.eq(photobookId));
        if (artistUuid != null && !artistUuid.isBlank()) {
            builder.and(smileSelection.artistUuid.eq(artistUuid));
        }

        return queryFactory
                .select(Projections.constructor(SmilePhotoFinalResponseDto.class,
                        smileSelection.finalImageUrl, smileSelection.artistUuid, user.name))
                .from(smileSelection)
                .join(user).on(smileSelection.artistUuid.eq(user.uuid))
                .where(builder)
                .fetch();
    }
}
