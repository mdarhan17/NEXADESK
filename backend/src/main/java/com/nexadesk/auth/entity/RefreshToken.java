package com.nexadesk.auth.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.nexadesk.user.entity.User;

import jakarta.persistence.*;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(
        name = "token_hash",
        nullable = false,
        unique = true,
        length = 64,
        updatable = false
    )
    private String tokenHash;

    @Column(
        name = "expires_at",
        nullable = false,
        updatable = false
    )
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    private boolean revoked = false;

    @Column(
        name = "created_at",
        nullable = false,
        updatable = false
    )
    private LocalDateTime createdAt;

    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;

    protected RefreshToken() {}

    public RefreshToken(
            User user,
            String tokenHash,
            LocalDateTime expiresAt) {

        this.user = Objects.requireNonNull(user);

        if (tokenHash == null ||
                !tokenHash.matches("[0-9a-f]{64}")) {

            throw new IllegalArgumentException(
                "Invalid refresh token hash"
            );
        }

        this.tokenHash = tokenHash;

        this.expiresAt =
            Objects.requireNonNull(expiresAt)
                .truncatedTo(ChronoUnit.MICROS);
    }

    @PrePersist
    protected void onCreate() {

        createdAt = LocalDateTime.now(ZoneOffset.UTC)
            .truncatedTo(ChronoUnit.MICROS);

        if (!expiresAt.isAfter(createdAt)) {

            throw new IllegalArgumentException(
                "Refresh token expiration must be in the future"
            );
        }
    }

    public boolean isExpiredAt(LocalDateTime now) {

        return !expiresAt.isAfter(
            Objects.requireNonNull(now)
        );
    }

    public boolean isUsableAt(LocalDateTime now) {

        Objects.requireNonNull(now);

        return createdAt != null
            && !now.isBefore(createdAt)
            && !revoked
            && !isExpiredAt(now);
    }

    public void revoke(LocalDateTime now) {

        Objects.requireNonNull(now);

        if (createdAt == null ||
                now.isBefore(createdAt)) {

            throw new IllegalArgumentException(
                "Invalid revocation timestamp"
            );
        }

        if (!revoked) {

            revoked = true;

            revokedAt =
                now.truncatedTo(ChronoUnit.MICROS);
        }
    }

    public Long getId() { return id; }

    public User getUser() { return user; }

    @JsonIgnore
    public String getTokenHash() { return tokenHash; }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public boolean isRevoked() { return revoked; }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getRevokedAt() {
        return revokedAt;
    }
}