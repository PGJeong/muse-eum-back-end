package com.muse_eum.app.auth.repository;

import com.muse_eum.app.common.domain.FanProfile;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FanProfileRepository extends JpaRepository<FanProfile, Long> {
    boolean existsByNickname(String nickname);

    boolean existsByUuid(String uuid);

    Optional<FanProfile> findByUuid(String uuid);

    void deleteByUuid(String uuid);
}
