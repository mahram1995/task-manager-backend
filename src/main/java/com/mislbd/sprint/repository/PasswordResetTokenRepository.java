package com.mislbd.sprint.repository;

import com.mislbd.sprint.entity.PasswordResetTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetTokenEntity, String> {
    void deleteByUserId(Long userId);
}
