package com.muse_eum.app.photobook.repository;

import com.muse_eum.app.common.domain.QEvent;
import com.muse_eum.app.common.domain.QLivePhoto;
import com.muse_eum.app.common.domain.QPhotobook;
import com.muse_eum.app.common.domain.QSmileDetectionFinal;
import com.muse_eum.app.common.domain.QUser;
import com.muse_eum.app.common.utils.CursorPage;
import com.muse_eum.app.photobook.dto.out.LivePhotoResponseDto;
import com.muse_eum.app.photobook.dto.out.PhotobookResponseDto;
import com.muse_eum.app.photobook.dto.out.SmileDetectionFinalResponseDto;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import java.util.Optional;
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
    private static final QSmileDetectionFinal smileDetectionFinal = QSmileDetectionFinal.smileDetectionFinal;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int DEFAULT_PAGE_NUMBER = 0;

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
    public List<SmileDetectionFinalResponseDto> findSmileFinalPhoto(Long photobookId, String artistUuid) {
        BooleanBuilder builder = new BooleanBuilder();
        builder.and(smileDetectionFinal.photobookId.eq(photobookId));
        if (artistUuid != null && !artistUuid.isBlank()) {
            builder.and(smileDetectionFinal.artistUuid.eq(artistUuid));
        }

        return queryFactory
                .select(Projections.constructor(SmileDetectionFinalResponseDto.class,
                        smileDetectionFinal.finalImageUrl, smileDetectionFinal.artistUuid, user.name))
                .from(smileDetectionFinal)
                .join(user).on(smileDetectionFinal.artistUuid.eq(user.uuid))
                .where(builder)
                .fetch();
    }

    @Override
    public CursorPage<PhotobookResponseDto> getPhotobookByPage(
            String uuid, String keyword, String sortBy, Long lastId,
            Integer pageSize, Integer pageNo
    ) {
        BooleanBuilder builder = new BooleanBuilder();
        builder.and(photobook.fanUuid.eq(uuid));
        Optional.ofNullable(keyword)
                .ifPresent(word -> builder.and(event.name.containsIgnoreCase(keyword)));
        if (sortBy.equals("latest")) {
            Optional.ofNullable(lastId)
                    .ifPresent(id -> builder.and(photobook.id.lt(id)));
        } else {
            Optional.ofNullable(lastId)
                    .ifPresent(id -> builder.and(photobook.id.gt(id)));
        }

        // 페이지와 페이지 크기 기본값 설정
        int currentPage = Optional.ofNullable(pageNo).orElse(DEFAULT_PAGE_NUMBER);
        int currentPageSize = Optional.ofNullable(pageSize).orElse(DEFAULT_PAGE_SIZE);

        // offset 계산
        int offset = currentPage == 0 ? 0 : (currentPage - 1) * currentPageSize;

        List<PhotobookResponseDto> photobooks = queryFactory
                .select(Projections.constructor(PhotobookResponseDto.class,
                        photobook.id, photobook.eventId, event.name, event.imageUrl))
                .from(photobook)
                .join(event).on(photobook.eventId.eq(event.id))
                .where(builder)
                .orderBy("latest".equals(sortBy)
                        ? photobook.id.desc()
                        : photobook.id.asc())
                .offset(offset)
                .limit(currentPageSize + 1)
                .fetch();

        // 다음 페이지의 커서 처리 및 hasNext 여부 판단
        Long nextCursor = null;
        boolean hasNext = photobooks.size() > currentPageSize;

        if (hasNext) {
            photobooks = photobooks.subList(0, currentPageSize);  // 실제 페이지 사이즈 만큼 자르기
            nextCursor = photobooks.get(photobooks.size() - 1).getPhotobookId();  // 마지막 항목의 ID를 커서로 설정
        }

        return new CursorPage<>(photobooks, nextCursor, hasNext, pageSize, pageNo);
    }
}
