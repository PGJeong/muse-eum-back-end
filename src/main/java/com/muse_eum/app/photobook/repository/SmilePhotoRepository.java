package com.muse_eum.app.photobook.repository;

import com.muse_eum.app.common.domain.SmileDetectionImage;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SmilePhotoRepository extends JpaRepository<SmileDetectionImage, Long> {
    List<SmileDetectionImage> findAllByArtistUuidAndPhotobookId(String artistUuid, Long photobookId);
    List<SmileDetectionImage> findAllByPhotobookId(Long photobookId);

    Long countByPhotobookIdAndArtistUuid(Long photobookId, String artistUuid);
}
