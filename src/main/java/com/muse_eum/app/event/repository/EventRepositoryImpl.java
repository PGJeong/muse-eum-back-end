package com.muse_eum.app.event.repository;

import com.muse_eum.app.common.domain.QEvent;
import com.muse_eum.app.common.domain.QEventFan;
import com.muse_eum.app.common.utils.CursorPage;
import com.muse_eum.app.event.dto.out.EventResponseDto;
import com.muse_eum.app.photobook.dto.out.PhotobookResponseDto;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class EventRepositoryImpl implements EventRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int DEFAULT_PAGE_NUMBER = 0;

    private static final QEvent event = QEvent.event;
    private static final QEventFan eventFan = QEventFan.eventFan;

    @Override
    public CursorPage<EventResponseDto> getEventByPage(
            String keyword, String sortBy, Long lastId, Integer pageSize, Integer pageNo) {
        BooleanBuilder builder = new BooleanBuilder();

        Optional.ofNullable(keyword)
                .ifPresent(word -> builder.and(event.name.containsIgnoreCase(keyword)));
        if (sortBy.equals("latest")) {
            Optional.ofNullable(lastId)
                    .ifPresent(id -> builder.and(event.id.lt(id)));
        } else {
            Optional.ofNullable(lastId)
                    .ifPresent(id -> builder.and(event.id.gt(id)));
        }

        // 페이지와 페이지 크기 기본값 설정
        int currentPage = Optional.ofNullable(pageNo).orElse(DEFAULT_PAGE_NUMBER);
        int currentPageSize = Optional.ofNullable(pageSize).orElse(DEFAULT_PAGE_SIZE);

        // offset 계산
        int offset = currentPage == 0 ? 0 : (currentPage - 1) * currentPageSize;

        List<EventResponseDto> events = queryFactory
                .select(Projections.constructor(EventResponseDto.class,
                        event.id, event.name, event.imageUrl, event.startAt, event.endAt, event.status))
                .from(event)
                .where(builder)
                .orderBy("latest".equals(sortBy)
                        ? event.id.desc()
                        : event.id.asc())
                .offset(offset)
                .limit(currentPageSize + 1)
                .fetch();

        // 다음 페이지의 커서 처리 및 hasNext 여부 판단
        Long nextCursor = null;
        boolean hasNext = events.size() > currentPageSize;

        if (hasNext) {
            events = events.subList(0, currentPageSize);  // 실제 페이지 사이즈 만큼 자르기
            nextCursor = events.get(events.size() - 1).getId();  // 마지막 항목의 ID를 커서로 설정
        }

        return new CursorPage<>(events, nextCursor, hasNext, pageSize, pageNo);
    }

    @Override
    public CursorPage<EventResponseDto> getEventByPage(
            String uuid, String keyword, String sortBy, Long lastId,
            Integer pageSize, Integer pageNo) {

        BooleanBuilder builder = new BooleanBuilder();

        builder.and(eventFan.fanUuid.eq(uuid));

        Optional.ofNullable(keyword)
                .ifPresent(word -> builder.and(event.name.containsIgnoreCase(keyword)));
        if (sortBy.equals("latest")) {
            Optional.ofNullable(lastId)
                    .ifPresent(id -> builder.and(event.id.lt(id)));
        } else {
            Optional.ofNullable(lastId)
                    .ifPresent(id -> builder.and(event.id.gt(id)));
        }

        // 페이지와 페이지 크기 기본값 설정
        int currentPage = Optional.ofNullable(pageNo).orElse(DEFAULT_PAGE_NUMBER);
        int currentPageSize = Optional.ofNullable(pageSize).orElse(DEFAULT_PAGE_SIZE);

        // offset 계산
        int offset = currentPage == 0 ? 0 : (currentPage - 1) * currentPageSize;

        List<EventResponseDto> events = queryFactory
                .select(Projections.constructor(EventResponseDto.class,
                        event.id, event.name, event.imageUrl, event.startAt, event.endAt, event.status))
                .from(eventFan)
                .join(event).on(event.id.eq(eventFan.eventId))
                .where(builder)
                .orderBy("latest".equals(sortBy)
                        ? event.id.desc()
                        : event.id.asc())
                .offset(offset)
                .limit(currentPageSize + 1)
                .fetch();

        // 다음 페이지의 커서 처리 및 hasNext 여부 판단
        Long nextCursor = null;
        boolean hasNext = events.size() > currentPageSize;

        if (hasNext) {
            events = events.subList(0, currentPageSize);  // 실제 페이지 사이즈 만큼 자르기
            nextCursor = events.get(events.size() - 1).getId();  // 마지막 항목의 ID를 커서로 설정
        }

        return new CursorPage<>(events, nextCursor, hasNext, pageSize, pageNo);
    }
}
