package com.muse_eum.app.auth.repository;

import com.muse_eum.app.common.domain.ManagerProfile;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ManagerProfileRepository extends JpaRepository<ManagerProfile, Long> {
    Optional<ManagerProfile> findByUuid(String uuid);

    void deleteByUuid(String uuid);

    boolean existsByGroupName(String groupName);

    boolean existsByUuid(String uuid);
}
