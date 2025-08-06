package com.muse_eum.app.common.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Table(name = "video_recordings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class VideoRecording {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "photobook_id", nullable = false)
    private Long photobookId;

    @Column(name = "fan_uuid", length = 36, nullable = false)
    private String fanUuid;

    @Column(name = "artist_uuid", length = 36, nullable = false)
    private String artistUuid;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Column(name = "file_url", nullable = false)
    private String fileUrl;

    @CreatedDate
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private Double duration;

    @Column(nullable = false)
    private Long size;
}
