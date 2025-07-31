package com.muse_eum.app.common.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "blocked_fans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BlockedFan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "manager_uuid", length = 36, nullable = false)
    private String managerUuid;

    @Column(name = "fan_uuid", length = 36, nullable = false)
    private String fanUuid;
}
