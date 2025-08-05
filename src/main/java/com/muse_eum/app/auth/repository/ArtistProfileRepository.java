package com.muse_eum.app.auth.repository;

import com.muse_eum.app.common.domain.ArtistProfile;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArtistProfileRepository extends JpaRepository<ArtistProfile, Long> {
    List<ArtistProfile> findAllByManagerUuid(String managerUuid);

    void deleteByUuid(String uuid);
}
