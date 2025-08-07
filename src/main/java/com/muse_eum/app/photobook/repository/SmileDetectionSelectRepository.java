package com.muse_eum.app.photobook.repository;

import com.muse_eum.app.common.domain.SmileDetectionSelect;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SmileDetectionSelectRepository extends JpaRepository<SmileDetectionSelect, Long> {
    List<SmileDetectionSelect> findAllByArtistUuidAndPhotobookId(String artistUuid, Long photobookId);
    List<SmileDetectionSelect> findAllByPhotobookId(Long photobookId);

    Long countByPhotobookIdAndArtistUuid(Long photobookId, String artistUuid);
}
