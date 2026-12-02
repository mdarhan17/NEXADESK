package com.nexadesk.auth.repository;

import com.nexadesk.auth.entity.RefreshToken;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository
        extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByTokenHash(
        String tokenHash
    );

    List<RefreshToken>
        findByUser_IdAndRevokedFalse(Long userId);

    List<RefreshToken>
        findByUser_IdAndRevokedFalseAndExpiresAtAfter(
            Long userId,
            LocalDateTime now
        );

    boolean existsByTokenHash(String tokenHash);
}