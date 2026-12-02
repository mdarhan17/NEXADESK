package com.nexadesk.audit;

import com.nexadesk.audit.entity.AuditLog;
import com.nexadesk.audit.repository.AuditLogRepository;

import com.nexadesk.auth.entity.RefreshToken;
import com.nexadesk.auth.repository.RefreshTokenRepository;
import com.nexadesk.auth.security.RefreshTokenHasher;

import com.nexadesk.settings.entity.SystemSetting;
import com.nexadesk.settings.repository.SystemSettingRepository;

import com.nexadesk.user.entity.*;
import com.nexadesk.user.repository.*;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.annotation.Rollback;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
    "spring.jpa.hibernate.ddl-auto=validate"
})
@Transactional
@Rollback
class SecurityPersistenceTests {

    @Autowired
    private AuditLogRepository auditLogs;

    @Autowired
    private RefreshTokenRepository tokens;

    @Autowired
    private SystemSettingRepository settings;

    @Autowired
    private UserRepository users;

    @Autowired
    private RoleRepository roles;

    @Autowired
    private EntityManager entityManager;

    private User createUser() {

        User user = new User(
            "Test Admin",
            UUID.randomUUID() + "@example.invalid",
            "!test-only-not-a-valid-password-hash!",
            null
        );

        user.assignRole(
            roles.findByName(RoleName.ADMIN)
                .orElseThrow()
        );

        return users.saveAndFlush(user);
    }

    private RefreshToken createToken(User user) {

        String raw = RefreshTokenHasher.generate();

        String hash = RefreshTokenHasher.hash(raw);

        return tokens.saveAndFlush(
            new RefreshToken(
                user,
                hash,
                LocalDateTime.now(ZoneOffset.UTC)
                    .plusDays(7)
            )
        );
    }

    @Test
    void auditLogCanStoreJsonDetails() {

        User actor = createUser();

        AuditLog audit = auditLogs.save(
            new AuditLog(
                actor,
                "TICKET_UPDATED",
                "TICKET",
                "101",
                Map.of(
                    "oldStatus", "OPEN",
                    "newStatus", "ASSIGNED"
                ),
                "127.0.0.1"
            )
        );

        entityManager.flush();

        Long id = audit.getId();

        entityManager.clear();

        AuditLog saved = auditLogs.findById(id)
            .orElseThrow();

        assertThat(saved.getAction())
            .isEqualTo("TICKET_UPDATED");

        assertThat(saved.getDetails())
            .containsEntry("oldStatus", "OPEN")
            .containsEntry("newStatus", "ASSIGNED");

        assertThat(saved.getActor().getId())
            .isEqualTo(actor.getId());

        assertThat(
            auditLogs
                .findByActor_IdOrderByCreatedAtDescIdDesc(
                    actor.getId(),
                    PageRequest.of(0, 10)
                ).getContent()
        ).extracting(AuditLog::getId)
            .contains(id);
    }

    @Test
    void refreshTokenHashCanBeStoredAndRetrieved() {

        User user = createUser();

        String raw = RefreshTokenHasher.generate();
        String hash = RefreshTokenHasher.hash(raw);

        RefreshToken token = tokens.saveAndFlush(
            new RefreshToken(
                user,
                hash,
                LocalDateTime.now(ZoneOffset.UTC)
                    .plusDays(7)
            )
        );

        Long id = token.getId();

        entityManager.clear();

        RefreshToken saved =
            tokens.findByTokenHash(hash).orElseThrow();

        assertThat(saved.getId()).isEqualTo(id);

        assertThat(saved.getTokenHash())
            .isEqualTo(hash)
            .isNotEqualTo(raw);

        assertThat(saved.isRevoked()).isFalse();

        assertThat(
            saved.isUsableAt(saved.getCreatedAt())
        ).isTrue();

        assertThat(
            saved.isExpiredAt(saved.getExpiresAt())
        ).isTrue();

        assertThat(
            saved.isUsableAt(saved.getExpiresAt())
        ).isFalse();
    }

    @Test
    void refreshTokenRevocationIsPersisted() {

        User user = createUser();

        RefreshToken token = createToken(user);

        LocalDateTime revokedAt =
            token.getCreatedAt().plusSeconds(1);

        token.revoke(revokedAt);

        token.revoke(revokedAt.plusSeconds(1));

        assertThat(token.getRevokedAt())
            .isEqualTo(revokedAt);

        tokens.saveAndFlush(token);

        Long id = token.getId();

        entityManager.clear();

        RefreshToken saved =
            tokens.findById(id).orElseThrow();

        assertThat(saved.isRevoked()).isTrue();

        assertThat(saved.getRevokedAt())
            .isEqualTo(revokedAt);

        assertThat(saved.isUsableAt(revokedAt))
            .isFalse();

        assertThat(
            tokens.findByUser_IdAndRevokedFalse(
                user.getId()
            )
        ).isEmpty();
    }

    @Test
    void systemSettingsCanBeUpdated() {

        User admin = createUser();

        String key = "test.setting." + UUID.randomUUID();

        SystemSetting setting =
            settings.saveAndFlush(
                new SystemSetting(
                    key,
                    "true",
                    "Temporary test setting",
                    admin
                )
            );

        setting.updateValue("false", admin);

        settings.saveAndFlush(setting);

        entityManager.clear();

        SystemSetting saved =
            settings.findBySettingKey(key)
                .orElseThrow();

        assertThat(saved.getSettingValue())
            .isEqualTo("false");

        assertThat(saved.getUpdatedBy().getId())
            .isEqualTo(admin.getId());

        assertThat(saved.getUpdatedAt())
            .isNotNull();
    }
}