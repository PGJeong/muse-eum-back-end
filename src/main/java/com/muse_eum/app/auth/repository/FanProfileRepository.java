package com.muse_eum.app.auth.repository;

import com.muse_eum.app.common.domain.FanProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FanProfileRepository extends JpaRepository<FanProfile, Long> {
    boolean existsByNickname(String nickname);

    void deleteByUuid(String uuid);
}
