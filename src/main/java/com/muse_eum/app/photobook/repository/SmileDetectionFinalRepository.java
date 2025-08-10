package com.muse_eum.app.photobook.repository;

import com.muse_eum.app.common.domain.SmileDetectionFinal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SmileDetectionFinalRepository extends JpaRepository<SmileDetectionFinal, Long> {
    boolean existsByArtistUuidAndPhotobookId(String artistUuid, Long photobookId);
    Optional<SmileDetectionFinal> findByArtistUuidAndPhotobookId(String artistUuid, Long photobookId);
    List<SmileDetectionFinal> findAllByPhotobookId(Long photobookId);
}
