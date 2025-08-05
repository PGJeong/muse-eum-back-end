package com.muse_eum.app.photobook.repository;

import com.muse_eum.app.common.domain.SmileSelection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SmileSelectionRepository extends JpaRepository<SmileSelection, Long> {
    boolean existsByArtistUuidAndPhotobookId(String artistUuid, Long photobookId);
    Optional<SmileSelection> findByArtistUuidAndPhotobookId(String artistUuid, Long photobookId);
    List<SmileSelection> findAllByPhotobookId(Long photobookId);
}
