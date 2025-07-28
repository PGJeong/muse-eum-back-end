package com.muse_eum.app.common.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "event_fans")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventFan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Column(name = "fan_uuid", length = 36, nullable = false)
    private String fanUuid;

    @Column(name = "fan_order", nullable = false)
    private int fanOrder;

}