package com.nexadesk.ticket;

import com.nexadesk.ticket.entity.*;
import com.nexadesk.ticket.repository.TicketRepository;

import com.nexadesk.category.entity.TicketCategory;
import com.nexadesk.category.repository.TicketCategoryRepository;

import com.nexadesk.sla.entity.SlaPolicy;
import com.nexadesk.sla.repository.SlaPolicyRepository;

import com.nexadesk.team.entity.Team;
import com.nexadesk.team.repository.TeamRepository;

import com.nexadesk.user.entity.User;
import com.nexadesk.user.entity.RoleName;
import com.nexadesk.user.repository.UserRepository;
import com.nexadesk.user.repository.RoleRepository;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.annotation.Rollback;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
    "spring.jpa.hibernate.ddl-auto=validate"
})
@Transactional
@Rollback
class TicketPersistenceTests {

    @Autowired
    private TicketRepository tickets;

    @Autowired
    private TicketCategoryRepository categories;

    @Autowired
    private SlaPolicyRepository policies;

    @Autowired
    private TeamRepository teams;

    @Autowired
    private UserRepository users;

    @Autowired
    private RoleRepository roles;

    @Autowired
    private EntityManager entityManager;

    private User createRequester() {

        User user = new User(
            "Test Employee",
            UUID.randomUUID() + "@example.invalid",
            "!test-only-not-a-valid-password-hash!",
            null
        );

        user.assignRole(
            roles.findByName(RoleName.EMPLOYEE)
                .orElseThrow()
        );

        return users.saveAndFlush(user);
    }

    private TicketCategory createCategory() {

        return categories.saveAndFlush(
            new TicketCategory(
                "Test Category " + UUID.randomUUID(),
                "Temporary category",
                null
            )
        );
    }

    private Ticket createTicket() {

        User requester = createRequester();
        TicketCategory category = createCategory();

        SlaPolicy policy = policies
            .findByPriority(TicketPriority.HIGH)
            .orElseGet(() -> policies.saveAndFlush(
                new SlaPolicy(
                    "Test SLA " + UUID.randomUUID(),
                    TicketPriority.HIGH,
                    30,
                    240
                )
            ));

        return tickets.saveAndFlush(
            new Ticket(
                "ND-" + UUID.randomUUID(),
                "Network connectivity issue",
                "Employee cannot access the network",
                TicketPriority.HIGH,
                requester,
                category,
                policy
            )
        );
    }

    @Test
    void categoryCanReferenceDefaultTeam() {

        Team team = teams.saveAndFlush(
            new Team(
                "Test Network Team " + UUID.randomUUID(),
                "Temporary support team",
                null,
                null
            )
        );

        TicketCategory category = categories.saveAndFlush(
            new TicketCategory(
                "Network " + UUID.randomUUID(),
                "Network support",
                team
            )
        );

        entityManager.clear();

        TicketCategory saved = categories
            .findById(category.getId())
            .orElseThrow();

        assertThat(saved.getDefaultTeam().getId())
            .isEqualTo(team.getId());

        assertThat(saved.isActive()).isTrue();

        assertThat(
            categories.findByDefaultTeam_Id(team.getId())
        ).extracting(TicketCategory::getId)
            .contains(category.getId());
    }

    @Test
    void ticketCanBeSavedAndRetrieved() {

        Ticket ticket = createTicket();

        Long requesterId = ticket.getRequester().getId();
        String ticketNumber = ticket.getTicketNumber();

        entityManager.clear();

        Ticket saved = tickets
            .findByTicketNumber(ticketNumber)
            .orElseThrow();

        assertThat(saved.getStatus())
            .isEqualTo(TicketStatus.OPEN);

        assertThat(saved.getPriority())
            .isEqualTo(TicketPriority.HIGH);

        assertThat(saved.getRequester().getId())
            .isEqualTo(requesterId);

        assertThat(saved.getSlaPolicy().getPriority())
            .isEqualTo(TicketPriority.HIGH);

        assertThat(saved.getCategory().getId())
            .isNotNull();

        assertThat(saved.getVersion()).isNotNull();

        assertThat(
            tickets.findByRequester_Id(
                requesterId,
                PageRequest.of(0, 10)
            ).getContent()
        ).extracting(Ticket::getId)
            .contains(saved.getId());
    }

    @Test
    void ticketVersionIncreasesAfterUpdate() {

        Ticket ticket = createTicket();

        Long initialVersion = ticket.getVersion();

        ticket.updateDetails(
            "Updated network issue",
            "Connectivity issue is affecting multiple devices"
        );

        tickets.saveAndFlush(ticket);

        entityManager.clear();

        Ticket updated = tickets
            .findById(ticket.getId())
            .orElseThrow();

        assertThat(updated.getVersion())
            .isGreaterThan(initialVersion);

        assertThat(updated.getTitle())
            .isEqualTo("Updated network issue");
    }
}