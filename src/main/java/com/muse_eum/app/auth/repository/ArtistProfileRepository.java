package com.muse_eum.app.auth.repository;

import com.muse_eum.app.common.domain.ArtistProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArtistProfileRepository extends JpaRepository<ArtistProfile, Long> {
}
