package com.muse_eum.app.event.dto.in;

import com.muse_eum.app.common.domain.Event;
import com.muse_eum.app.common.enums.EventStatus;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.List;
import lombok.*;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

import org.springframework.web.multipart.MultipartFile;

@Builder
@Getter
public class EventRequestDto {
    private String name;
    private OffsetDateTime startAt;
    private OffsetDateTime endAt;
    private Integer breaktime;
    private Integer calltime;
    private String notice;
    private String description;
    private MultipartFile image;
    private MultipartFile fanList;
    private List<String> artistUuids;

    public Event toEntity(String imageUrl, String uuid) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startAt = this.startAt.toLocalDateTime();
        LocalDateTime endAt = this.endAt.toLocalDateTime();

        EventStatus initialStatus;
        if (now.isBefore(startAt)) {
            initialStatus = EventStatus.WAITING;
        } else if (now.isAfter(endAt)) {
            initialStatus = EventStatus.ENDED;
        } else {
            initialStatus = EventStatus.ONGOING;
        }
        return Event.builder()
                .name(name)
                .startAt(startAt)
                .endAt(endAt)
                .breaktime(breaktime)
                .calltime(calltime)
                .notice(notice)
                .description(description)
                .imageUrl(imageUrl)
                .managerUuid(uuid)
                .status(initialStatus)
                .build();
    }
}
