package com.nexadesk.team;

import com.nexadesk.department.entity.Department;
import com.nexadesk.department.repository.DepartmentRepository;

import com.nexadesk.user.entity.User;
import com.nexadesk.user.entity.RoleName;
import com.nexadesk.user.repository.UserRepository;
import com.nexadesk.user.repository.RoleRepository;

import com.nexadesk.team.entity.*;
import com.nexadesk.team.repository.*;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.annotation.Rollback;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
    "spring.jpa.hibernate.ddl-auto=validate"
})
@Transactional
@Rollback
class TeamPersistenceTests {

    @Autowired
    private TeamRepository teams;

    @Autowired
    private TeamMemberRepository members;

    @Autowired
    private DepartmentRepository departments;

    @Autowired
    private UserRepository users;

    @Autowired
    private RoleRepository roles;

    @Autowired
    private EntityManager entityManager;

    private Department createDepartment() {

        return departments.saveAndFlush(
            new Department(
                "Test IT " + UUID.randomUUID(),
                "Temporary test department"
            )
        );
    }

    private User createUser(
            Department department,
            RoleName roleName) {

        User user = new User(
            "Test " + roleName.name(),
            UUID.randomUUID() + "@example.invalid",
            "!test-only-not-a-valid-password-hash!",
            department
        );

        user.assignRole(
            roles.findByName(roleName).orElseThrow()
        );

        return users.saveAndFlush(user);
    }

    private Team createTeam(
            Department department,
            User manager) {

        return teams.saveAndFlush(
            new Team(
                "Test Support " + UUID.randomUUID(),
                "Temporary test team",
                department,
                manager
            )
        );
    }

    @Test
    void teamDepartmentAndManagerMappingWorks() {

        Department department = createDepartment();

        User manager = createUser(
            department,
            RoleName.MANAGER
        );

        Team team = createTeam(department, manager);

        Long teamId = team.getId();

        entityManager.clear();

        Team saved = teams.findById(teamId)
            .orElseThrow();

        assertThat(saved.getDepartment().getId())
            .isEqualTo(department.getId());

        assertThat(saved.getManager().getId())
            .isEqualTo(manager.getId());

        assertThat(saved.isActive()).isTrue();

        assertThat(
            teams.findByManager_Id(manager.getId())
        ).extracting(Team::getId)
            .contains(teamId);
    }

    @Test
    void userCanBelongToMultipleTeams() {

        Department department = createDepartment();

        User manager = createUser(
            department,
            RoleName.MANAGER
        );

        User agent = createUser(
            department,
            RoleName.SUPPORT_AGENT
        );

        Team first = createTeam(department, manager);
        Team second = createTeam(department, manager);

        members.saveAndFlush(
            new TeamMember(first, agent)
        );

        members.saveAndFlush(
            new TeamMember(second, agent)
        );

        entityManager.clear();

        assertThat(
            members.findByUser_Id(agent.getId())
        ).hasSize(2);

        assertThat(
            members.countByTeam_Id(first.getId())
        ).isEqualTo(1L);

        TeamMember saved = members.findById(
            new TeamMemberId(
                first.getId(),
                agent.getId()
            )
        ).orElseThrow();

        assertThat(saved.getJoinedAt()).isNotNull();

        assertThat(
            members.existsByTeam_IdAndUser_Id(
                first.getId(),
                agent.getId()
            )
        ).isTrue();
    }

    @Test
    void teamCanBeDeactivated() {

        Department department = createDepartment();

        User manager = createUser(
            department,
            RoleName.MANAGER
        );

        Team team = createTeam(department, manager);

        team.deactivate();

        teams.saveAndFlush(team);

        Long teamId = team.getId();

        entityManager.clear();

        assertThat(
            teams.findById(teamId)
                .orElseThrow()
                .isActive()
        ).isFalse();

        assertThat(teams.findByActiveTrue())
            .extracting(Team::getId)
            .doesNotContain(teamId);
    }
}