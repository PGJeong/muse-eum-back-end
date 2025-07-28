package com.muse_eum.app.common.domain;

import com.muse_eum.app.common.enums.ReportKeyword;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;


@Entity
@Table(name = "reports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "manager_uuid", length = 36, nullable = false)
    private String managerUuid;

    @Column(name = "video_recordings_id", nullable = false)
    private Long videoRecordingsId;

    @Column(name = "reported_at", nullable = false)
    private LocalDateTime reportedAt;

    @Column(name = "is_checked", nullable = false)
    private Boolean isChecked = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReportKeyword keyword;

}
