package com.nexadesk.auth;

import com.nexadesk.auth.service.PasswordService;
import com.nexadesk.user.entity.User;
import com.nexadesk.user.entity.RoleName;
import com.nexadesk.user.repository.UserRepository;
import com.nexadesk.user.repository.RoleRepository;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.annotation.Rollback;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@Rollback
class PasswordPersistenceTests {

    @Autowired private PasswordService passwords;
    @Autowired private UserRepository users;
    @Autowired private RoleRepository roles;
    @Autowired private EntityManager entityManager;
    @Autowired private JdbcTemplate jdbc;

    @Test
    void databaseStoresOnlyEncodedPassword() {

        String rawPassword =
            "Temporary integration test passphrase";

        String hash = passwords.encode(rawPassword);

        String email =
            UUID.randomUUID() + "@example.invalid";

        User user = new User(
            "Password Test Employee",
            email,
            hash,
            null
        );

        user.assignRole(
            roles.findByName(RoleName.EMPLOYEE)
                .orElseThrow()
        );

        users.saveAndFlush(user);

        Long id = user.getId();

        entityManager.clear();

        User saved = users.findByEmailIgnoreCase(email)
            .orElseThrow();

        String storedHash = jdbc.queryForObject(
            """
            SELECT password_hash
            FROM users
            WHERE id = ?
            """,
            String.class,
            id
        );

        assertThat(saved.getPasswordHash())
            .isEqualTo(hash);

        assertThat(storedHash)
            .hasSize(60)
            .isEqualTo(hash)
            .isNotEqualTo(rawPassword);

        assertThat(passwords.matches(rawPassword, storedHash))
            .isTrue();

        assertThat(passwords.matches("Wrong password", storedHash))
            .isFalse();
    }
}