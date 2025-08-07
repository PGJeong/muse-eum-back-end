package com.muse_eum.app.common.domain;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "smile_selection")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SmileSelection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "artist_uuid", length = 36)
    private String artistUuid;

    @Column(name = "is_selected")
    private Boolean isSelected;

    @Column(name = "final_image_url")
    private String finalImageUrl;

    @Column(name = "photobook_id")
    private Long photobookId;

    public void updateSelected() {
        this.isSelected = true;
    }

    public void updateFinalImageUrl(String imageUrl) {
        this.finalImageUrl = imageUrl;
    }
}
