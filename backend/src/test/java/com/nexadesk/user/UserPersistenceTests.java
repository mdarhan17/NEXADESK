package com.nexadesk.user;

import com.nexadesk.user.entity.*;
import com.nexadesk.user.repository.*;
import com.nexadesk.department.entity.Department;
import com.nexadesk.department.repository.DepartmentRepository;

import jakarta.persistence.EntityManager;

import java.util.UUID;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.annotation.Rollback;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
    "spring.jpa.hibernate.ddl-auto=validate"
})
@Transactional
@Rollback
class UserPersistenceTests {

    @Autowired
    private UserRepository users;

    @Autowired
    private RoleRepository roles;

    @Autowired
    private DepartmentRepository departments;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void databaseSchemaExists() {

        List<String> tables = jdbcTemplate.queryForList(
            """
            SELECT table_name
            FROM information_schema.tables
            WHERE table_schema = DATABASE()
            AND table_type = 'BASE TABLE'
            """,
            String.class
        );

        assertThat(tables).contains(
            "departments",
            "users",
            "roles",
            "user_roles",
            "teams",
            "team_members",
            "ticket_categories",
            "sla_policies",
            "tickets",
            "ticket_comments",
            "ticket_attachments",
            "ticket_status_history",
            "notifications",
            "audit_logs",
            "refresh_tokens",
            "system_settings"
        );
    }

    @Test
    void defaultRolesExist() {

        assertThat(roles.findAll())
            .extracting(Role::getName)
            .contains(
                RoleName.ADMIN,
                RoleName.EMPLOYEE,
                RoleName.SUPPORT_AGENT,
                RoleName.MANAGER
            );
    }

    @Test
    void userDepartmentAndRoleMappingWorks() {

        String suffix = UUID.randomUUID().toString();
        String email = "test-" + suffix + "@example.invalid";

        Department department = departments.saveAndFlush(
            new Department(
                "Test department " + suffix,
                "Temporary integration test"
            )
        );

        Role employee = roles.findByName(RoleName.EMPLOYEE)
            .orElseThrow();

        User user = new User(
            "Test Employee",
            email,
            "!test-only-not-a-valid-password-hash!",
            department
        );

        user.assignRole(employee);

        users.saveAndFlush(user);

        Long userId = user.getId();

        entityManager.clear();

        User saved = users.findByEmailIgnoreCase(email)
            .orElseThrow();

        assertThat(saved.getId()).isEqualTo(userId);

        assertThat(saved.getFullName())
            .isEqualTo("Test Employee");

        assertThat(saved.getDepartment().getName())
            .isEqualTo("Test department " + suffix);

        assertThat(saved.getRoles())
            .extracting(Role::getName)
            .containsExactly(RoleName.EMPLOYEE);

        assertThat(saved.getCreatedAt()).isNotNull();

        assertThat(users.existsByEmailIgnoreCase(email))
            .isTrue();

        Integer mappings = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM user_roles WHERE user_id = ?",
            Integer.class,
            userId
        );

        assertThat(mappings).isEqualTo(1);
    }
}