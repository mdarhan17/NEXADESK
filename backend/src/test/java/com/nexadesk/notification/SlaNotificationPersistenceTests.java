package com.nexadesk.notification;

import com.nexadesk.notification.entity.*;
import com.nexadesk.notification.repository.NotificationRepository;

import com.nexadesk.ticket.entity.*;
import com.nexadesk.ticket.repository.TicketRepository;

import com.nexadesk.category.entity.TicketCategory;
import com.nexadesk.category.repository.TicketCategoryRepository;

import com.nexadesk.sla.entity.SlaPolicy;
import com.nexadesk.sla.repository.SlaPolicyRepository;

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
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
    "spring.jpa.hibernate.ddl-auto=validate"
})
@Transactional
@Rollback
class SlaNotificationPersistenceTests {

    @Autowired
    private NotificationRepository notifications;

    @Autowired
    private TicketRepository tickets;

    @Autowired
    private TicketCategoryRepository categories;

    @Autowired
    private SlaPolicyRepository policies;

    @Autowired
    private UserRepository users;

    @Autowired
    private RoleRepository roles;

    @Autowired
    private EntityManager entityManager;

    private User createUser() {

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

    private Ticket createTicket(boolean withSla) {

        User requester = createUser();

        TicketCategory category =
            categories.saveAndFlush(
                new TicketCategory(
                    "Test SLA Category " + UUID.randomUUID(),
                    "Temporary integration test",
                    null
                )
            );

        SlaPolicy policy = withSla
            ? policies.findByPriority(TicketPriority.HIGH)
                .orElseGet(() -> policies.saveAndFlush(
                    new SlaPolicy(
                        "Test SLA " + UUID.randomUUID(),
                        TicketPriority.HIGH,
                        30,
                        240
                    )
                ))
            : null;

        Ticket ticket = tickets.saveAndFlush(
            new Ticket(
                "ND-" + UUID.randomUUID(),
                "Network issue",
                "SLA testing",
                TicketPriority.HIGH,
                requester,
                category,
                policy
            )
        );

        Long id = ticket.getId();

        entityManager.clear();

        return tickets.findById(id).orElseThrow();
    }

    @Test
    void slaDeadlinesAreCalculatedAndPersisted() {

        Ticket ticket = createTicket(true);

        ticket.initializeSlaDeadlines();

        LocalDateTime expectedResponse =
            ticket.getCreatedAt().plusMinutes(
                ticket.getSlaPolicy().getResponseMinutes()
            );

        LocalDateTime expectedResolution =
            ticket.getCreatedAt().plusMinutes(
                ticket.getSlaPolicy().getResolutionMinutes()
            );

        tickets.saveAndFlush(ticket);

        Long id = ticket.getId();

        entityManager.clear();

        Ticket saved = tickets.findById(id)
            .orElseThrow();

        assertThat(saved.getResponseDueAt())
            .isEqualTo(expectedResponse);

        assertThat(saved.getResolutionDueAt())
            .isEqualTo(expectedResolution);

        assertThat(
            saved.isSlaBreachedAt(expectedResponse)
        ).isFalse();

        saved.recordFirstResponse(expectedResponse);

        assertThat(
            saved.isSlaBreachedAt(expectedResolution)
        ).isFalse();

        saved.refreshSlaBreach(
            expectedResolution.plusSeconds(1)
        );

        assertThat(saved.isSlaBreached()).isTrue();

        tickets.saveAndFlush(saved);

        entityManager.clear();

        assertThat(
            tickets.findById(id).orElseThrow().isSlaBreached()
        ).isTrue();
    }

    @Test
    void missingResponseAndMissingPolicyAreHandled() {

        Ticket ticket = createTicket(true);

        ticket.initializeSlaDeadlines();

        assertThat(
            ticket.isSlaBreachedAt(
                ticket.getResponseDueAt().plusSeconds(1)
            )
        ).isTrue();

        Ticket withoutSla = createTicket(false);

        withoutSla.initializeSlaDeadlines();

        assertThat(withoutSla.getResponseDueAt())
            .isNull();

        assertThat(withoutSla.getResolutionDueAt())
            .isNull();

        assertThat(
            withoutSla.isSlaBreachedAt(
                withoutSla.getCreatedAt().plusDays(1)
            )
        ).isFalse();
    }

    @Test
    void notificationsAreFilteredByUser() {

        User firstUser = createUser();
        User secondUser = createUser();

        Notification first = notifications.saveAndFlush(
            new Notification(
                firstUser,
                null,
                "Welcome",
                "Welcome to NexaDesk",
                NotificationType.SYSTEM
            )
        );

        notifications.saveAndFlush(
            new Notification(
                secondUser,
                null,
                "System update",
                "Maintenance announcement",
                NotificationType.SYSTEM
            )
        );

        entityManager.clear();

        assertThat(
            notifications.countByUser_IdAndReadFalse(
                firstUser.getId()
            )
        ).isEqualTo(1L);

        assertThat(
            notifications.findByUser_IdAndReadFalseOrderByCreatedAtDescIdDesc(
                firstUser.getId(),
                PageRequest.of(0, 10)
            ).getContent()
        ).extracting(Notification::getId)
            .containsExactly(first.getId());

        assertThat(
            notifications.findByIdAndUser_Id(
                first.getId(),
                secondUser.getId()
            )
        ).isEmpty();
    }

    @Test
    void notificationReadStatusIsPersisted() {

        Ticket ticket = createTicket(false);

        Notification notification =
            notifications.saveAndFlush(
                new Notification(
                    ticket.getRequester(),
                    ticket,
                    "Ticket created",
                    "Your support request is registered",
                    NotificationType.TICKET_CREATED
                )
            );

        assertThat(notification.isRead()).isFalse();

        notification.markAsRead();

        LocalDateTime firstReadAt =
            notification.getReadAt();

        notification.markAsRead();

        assertThat(notification.getReadAt())
            .isEqualTo(firstReadAt);

        notifications.saveAndFlush(notification);

        Long id = notification.getId();

        entityManager.clear();

        Notification saved =
            notifications.findById(id).orElseThrow();

        assertThat(saved.isRead()).isTrue();

        assertThat(saved.getReadAt()).isNotNull();

        assertThat(saved.getTicket().getId())
            .isEqualTo(ticket.getId());

        saved.markAsUnread();

        notifications.saveAndFlush(saved);

        entityManager.clear();

        Notification unread =
            notifications.findById(id).orElseThrow();

        assertThat(unread.isRead()).isFalse();

        assertThat(unread.getReadAt()).isNull();
    }
}