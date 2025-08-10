package com.muse_eum.app.common.domain;


import com.muse_eum.app.common.enums.EventStatus;
import com.muse_eum.app.event.dto.in.EventUpdateRequestDto;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Table(name = "events")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Slf4j
@EntityListeners(AuditingEntityListener.class)
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "manager_uuid", length = 36, nullable = false)
    private String managerUuid;

    @Column(nullable = false)
    private String name;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "start_at", nullable = false)
    private LocalDateTime startAt;

    @Column(name = "end_at", nullable = false)
    private LocalDateTime endAt;

    @Column(nullable = false)
    private int breaktime;

    @Column(nullable = false)
    private int calltime;

    @Column(nullable = false)
    private String notice;

    @Column(nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventStatus status;

    @CreatedDate
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public void updateInfo(EventUpdateRequestDto requestDto) {
        log.info("수정 : {}", requestDto.getName());
        if (requestDto.getName() != null) {
            this.name = requestDto.getName();
        }
        if (requestDto.getStartAt() != null) {
            this.startAt = requestDto.getStartAt();
        }
        if (requestDto.getEndAt() != null) {
            this.endAt = requestDto.getEndAt();
        }
        if (requestDto.getBreakTime() != null) {
            this.breaktime = requestDto.getBreakTime();
        }
        if (requestDto.getCallTime() != null) {
            this.calltime = requestDto.getCallTime();
        }
        if (requestDto.getNotice() != null) {
            this.notice = requestDto.getNotice();
        }
        if (requestDto.getDescription() != null) {
            this.description = requestDto.getDescription();
        }
    }

    public void updateImage(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void updateStatus(EventStatus status) {
        this.status = status;
    }
}