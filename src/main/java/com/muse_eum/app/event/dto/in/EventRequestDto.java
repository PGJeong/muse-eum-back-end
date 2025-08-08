package com.muse_eum.app.event.dto.in;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.muse_eum.app.common.domain.Event;
import com.muse_eum.app.common.enums.EventStatus;
import java.util.List;
import lombok.*;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

import org.springframework.web.multipart.MultipartFile;

@Data
public class EventRequestDto {
    private String name;
    private OffsetDateTime startAt;
    private OffsetDateTime  endAt;
    private Integer breaktime;
    private Integer calltime;
    private String notice;
    private String description;
    private MultipartFile image;
    private MultipartFile fanList;
    private List<String> artistUuids;

    public Event toEntity(String imageUrl, String uuid) {
        return Event.builder()
                .name(name)
                .startAt(startAt.toLocalDateTime())
                .endAt(endAt.toLocalDateTime())
                .breaktime(breaktime)
                .calltime(calltime)
                .notice(notice)
                .description(description)
                .imageUrl(imageUrl)
                .managerUuid(uuid)
                .status(EventStatus.WAITING)
                .build();
    }
}
