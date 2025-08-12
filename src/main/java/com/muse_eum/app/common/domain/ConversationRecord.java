package com.muse_eum.app.common.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Table(name = "conversation_record")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class ConversationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fan_uuid", length = 36, nullable = false)
    private String fanUuid;

    @Column(name = "artist_uuid", length = 36, nullable = false)
    private String artistUuid;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @CreatedDate
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(nullable = false, columnDefinition = "json")
    private String content;

    @Column(columnDefinition = "MEDIUMTEXT")
    private String summary;

    public void updateSummary(String summary) {
        this.summary = summary;
    }

}