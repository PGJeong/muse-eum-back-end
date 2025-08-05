package com.muse_eum.app.photobook.repository;

import com.muse_eum.app.common.domain.LivePhoto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LivePhotoRepository extends JpaRepository<LivePhoto, Long> {
}
