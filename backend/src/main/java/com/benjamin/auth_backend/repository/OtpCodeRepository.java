package com.benjamin.auth_backend.repository;

import com.benjamin.auth_backend.model.OtpCode;
import com.benjamin.auth_backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface OtpCodeRepository extends JpaRepository<OtpCode, Long> {
    Optional<OtpCode> findTopByUserOrderByExpiresAtDesc(User user);
}
