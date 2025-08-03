package com.muse_eum.app.photobook.repository;

import com.muse_eum.app.common.domain.QEvent;
import com.muse_eum.app.common.domain.QPhotobook;
import com.muse_eum.app.photobook.dto.out.PhotobookResponseDto;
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

    @Override
    public List<PhotobookResponseDto> findPhotobooks(String uuid, String keyword) {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(photobook.fanUuid.eq(uuid));
        if (keyword!=null && !keyword.isBlank()) {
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
}
