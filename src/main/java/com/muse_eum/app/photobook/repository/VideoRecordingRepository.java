package com.muse_eum.app.photobook.repository;

import com.muse_eum.app.common.domain.VideoRecording;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VideoRecordingRepository extends JpaRepository<VideoRecording, Long> {
    List<VideoRecording> findByPhotobookId(Long photobookId);

    Optional<VideoRecording> findByPhotobookIdAndArtistUuid(Long photobookId, String artistUuid);
}
