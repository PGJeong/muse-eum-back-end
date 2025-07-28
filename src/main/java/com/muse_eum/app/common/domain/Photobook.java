package com.muse_eum.app.common.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "photobooks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Photobook {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fan_uuid", length = 36, nullable = false)
    private String fanUuid;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
