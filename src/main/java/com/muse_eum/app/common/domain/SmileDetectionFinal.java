package com.muse_eum.app.common.domain;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "smile_detection_final")
public class SmileDetectionFinal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "artist_uuid", length = 36)
    private String artistUuid;

    @Column(name = "final_image_url")
    private String finalImageUrl;

    @Column(name = "photobook_id")
    private Long photobookId;
}
