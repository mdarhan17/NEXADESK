package com.nexadesk.database;

import jakarta.persistence.EntityManagerFactory;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
    "spring.jpa.hibernate.ddl-auto=validate"
})
class DatabaseArchitectureTests {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    private static final List<String> EXPECTED_TABLES =
        List.of(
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

    // Test 1: Database tables and mapped entities

    @Test
    void allTablesAndEntitiesExist() {

        List<String> tables = jdbc.queryForList(
            """
            SELECT table_name
            FROM information_schema.tables
            WHERE table_schema = DATABASE()
              AND table_type = 'BASE TABLE'
              AND engine = 'InnoDB'
            """,
            String.class
        );

        assertThat(tables)
            .containsAll(EXPECTED_TABLES);

        Set<String> entities =
            entityManagerFactory.getMetamodel()
                .getEntities()
                .stream()
                .map(entity ->
                    entity.getJavaType().getSimpleName()
                )
                .collect(
                    java.util.stream.Collectors.toSet()
                );

        assertThat(entities).contains(
            "Department",
            "User",
            "Role",
            "Team",
            "TeamMember",
            "TicketCategory",
            "SlaPolicy",
            "Ticket",
            "TicketComment",
            "TicketAttachment",
            "TicketStatusHistory",
            "Notification",
            "AuditLog",
            "RefreshToken",
            "SystemSetting"
        );
    }

    // Test 2: Primary keys and unique constraints

    @Test
    void primaryKeysAndUniqueConstraintsExist() {

        List<String> primaryKeys = jdbc.queryForList(
            """
            SELECT table_name
            FROM information_schema.table_constraints
            WHERE table_schema = DATABASE()
              AND constraint_type = 'PRIMARY KEY'
            """,
            String.class
        );

        assertThat(primaryKeys)
            .containsAll(EXPECTED_TABLES);

        List<String> compositeKeys = jdbc.queryForList(
            """
            SELECT CONCAT(
                table_name, ':',
                GROUP_CONCAT(
                    column_name
                    ORDER BY ordinal_position
                    SEPARATOR ','
                )
            )
            FROM information_schema.key_column_usage
            WHERE table_schema = DATABASE()
              AND constraint_name = 'PRIMARY'
              AND table_name IN (
                  'user_roles',
                  'team_members'
              )
            GROUP BY table_name
            """,
            String.class
        );

        assertThat(compositeKeys).contains(
            "user_roles:user_id,role_id",
            "team_members:team_id,user_id"
        );

        List<String> uniqueKeys = jdbc.queryForList(
            """
            SELECT CONCAT(
                table_name, ':',
                GROUP_CONCAT(
                    column_name
                    ORDER BY seq_in_index
                    SEPARATOR ','
                )
            )
            FROM information_schema.statistics
            WHERE table_schema = DATABASE()
              AND non_unique = 0
              AND index_name <> 'PRIMARY'
            GROUP BY table_name, index_name
            """,
            String.class
        );

        assertThat(uniqueKeys).contains(
            "users:email",
            "roles:name",
            "departments:name",
            "teams:name",
            "ticket_categories:name",
            "sla_policies:priority",
            "tickets:ticket_number",
            "ticket_attachments:storage_key",
            "refresh_tokens:token_hash",
            "system_settings:setting_key"
        );
    }

    // Test 3: All expected foreign key relationships

    @Test
    void foreignKeyRelationshipsExist() {

        List<String> foreignKeys = jdbc.queryForList(
            """
            SELECT CONCAT(
                table_name, '.',
                column_name, ' -> ',
                referenced_table_name, '.',
                referenced_column_name
            )
            FROM information_schema.key_column_usage
            WHERE table_schema = DATABASE()
              AND referenced_table_schema = DATABASE()
              AND referenced_table_name IS NOT NULL
            """,
            String.class
        );

        assertThat(foreignKeys).contains(
            "users.department_id -> departments.id",

            "user_roles.user_id -> users.id",
            "user_roles.role_id -> roles.id",

            "teams.department_id -> departments.id",
            "teams.manager_id -> users.id",

            "team_members.team_id -> teams.id",
            "team_members.user_id -> users.id",

            "ticket_categories.default_team_id -> teams.id",

            "tickets.requester_id -> users.id",
            "tickets.assigned_agent_id -> users.id",
            "tickets.assigned_team_id -> teams.id",
            "tickets.category_id -> ticket_categories.id",
            "tickets.sla_policy_id -> sla_policies.id",

            "ticket_comments.ticket_id -> tickets.id",
            "ticket_comments.author_id -> users.id",

            "ticket_attachments.ticket_id -> tickets.id",
            "ticket_attachments.uploaded_by -> users.id",

            "ticket_status_history.ticket_id -> tickets.id",
            "ticket_status_history.changed_by -> users.id",

            "notifications.user_id -> users.id",
            "notifications.ticket_id -> tickets.id",

            "audit_logs.actor_id -> users.id",

            "refresh_tokens.user_id -> users.id",

            "system_settings.updated_by -> users.id"
        );
    }

    // Test 4: Enforced check constraints

    @Test
    void checkConstraintsAreEnforced() {

        Integer ticketChecks = jdbc.queryForObject(
            """
            SELECT COUNT(*)
            FROM information_schema.table_constraints
            WHERE table_schema = DATABASE()
              AND table_name = 'tickets'
              AND constraint_type = 'CHECK'
              AND enforced = 'YES'
            """,
            Integer.class
        );

        Integer slaChecks = jdbc.queryForObject(
            """
            SELECT COUNT(*)
            FROM information_schema.table_constraints
            WHERE table_schema = DATABASE()
              AND table_name = 'sla_policies'
              AND constraint_type = 'CHECK'
              AND enforced = 'YES'
            """,
            Integer.class
        );

        Integer attachmentChecks = jdbc.queryForObject(
            """
            SELECT COUNT(*)
            FROM information_schema.table_constraints
            WHERE table_schema = DATABASE()
              AND table_name = 'ticket_attachments'
              AND constraint_type = 'CHECK'
              AND enforced = 'YES'
            """,
            Integer.class
        );

        assertThat(ticketChecks).isGreaterThanOrEqualTo(2);
        assertThat(slaChecks).isGreaterThanOrEqualTo(3);
        assertThat(attachmentChecks).isGreaterThanOrEqualTo(1);
    }

    // Test 5: Query performance indexes

    @Test
    void importantIndexesExist() {

        List<String> indexes = jdbc.queryForList(
            """
            SELECT DISTINCT CONCAT(
                table_name, ':', index_name
            )
            FROM information_schema.statistics
            WHERE table_schema = DATABASE()
              AND is_visible = 'YES'
            """,
            String.class
        );

        assertThat(indexes).contains(
            "tickets:idx_ticket_status",
            "tickets:idx_ticket_priority",
            "tickets:idx_ticket_created",
            "tickets:idx_ticket_sla",
            "tickets:idx_ticket_agent_status",
            "tickets:idx_ticket_team_status",

            "ticket_comments:idx_comments_ticket_created",

            "ticket_status_history:idx_history_ticket_date",

            "notifications:idx_notification_user_read",

            "audit_logs:idx_audit_created",
            "audit_logs:idx_audit_entity",

            "refresh_tokens:idx_refresh_expiry"
        );
    }
}