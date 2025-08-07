package com.muse_eum.app.auth.repository;

import com.muse_eum.app.common.domain.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);

    Optional<User> findByUuid(String uuid);

    void deleteByUuid(String uuid);
}
