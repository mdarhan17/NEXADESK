package com.nexadesk.ticket;

import com.nexadesk.ticket.entity.*;
import com.nexadesk.ticket.repository.*;

import com.nexadesk.attachment.entity.TicketAttachment;
import com.nexadesk.attachment.repository.TicketAttachmentRepository;

import com.nexadesk.category.entity.TicketCategory;
import com.nexadesk.category.repository.TicketCategoryRepository;

import com.nexadesk.user.entity.*;
import com.nexadesk.user.repository.*;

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
class TicketActivityPersistenceTests {

    @Autowired private TicketRepository tickets;
    @Autowired private TicketCommentRepository comments;
    @Autowired private TicketAttachmentRepository attachments;
    @Autowired private TicketStatusHistoryRepository history;
    @Autowired private TicketCategoryRepository categories;
    @Autowired private UserRepository users;
    @Autowired private RoleRepository roles;
    @Autowired private EntityManager entityManager;

    private User createUser(RoleName roleName) {

        User user = new User(
            "Test " + roleName.name(),
            UUID.randomUUID() + "@example.invalid",
            "!test-only-not-a-valid-password-hash!",
            null
        );

        user.assignRole(
            roles.findByName(roleName).orElseThrow()
        );

        return users.saveAndFlush(user);
    }

    private Ticket createTicket() {

        User requester = createUser(RoleName.EMPLOYEE);

        TicketCategory category = categories.saveAndFlush(
            new TicketCategory(
                "Test Activity " + UUID.randomUUID(),
                "Temporary test category",
                null
            )
        );

        return tickets.saveAndFlush(
            new Ticket(
                "ND-" + UUID.randomUUID(),
                "Test network issue",
                "Testing ticket activity",
                TicketPriority.MEDIUM,
                requester,
                category,
                null
            )
        );
    }

    @Test
    void publicCommentsExcludeInternalNotes() {

        Ticket ticket = createTicket();
        User agent = createUser(RoleName.SUPPORT_AGENT);

        comments.saveAndFlush(
            new TicketComment(
                ticket,
                ticket.getRequester(),
                "Unable to connect",
                false
            )
        );

        comments.saveAndFlush(
            new TicketComment(
                ticket,
                agent,
                "Internal investigation note",
                true
            )
        );

        Long ticketId = ticket.getId();

        entityManager.clear();

        assertThat(
            comments.findByTicket_IdOrderByCreatedAtAscIdAsc(
                ticketId
            )
        ).hasSize(2);

        assertThat(
            comments.findByTicket_IdAndInternalFalseOrderByCreatedAtAscIdAsc(
                ticketId
            )
        ).extracting(TicketComment::getCommentText)
            .containsExactly("Unable to connect");
    }

    @Test
    void attachmentMetadataCanBeStored() {

        Ticket ticket = createTicket();

        String key = UUID.randomUUID() + ".png";

        TicketAttachment attachment =
            attachments.saveAndFlush(
                new TicketAttachment(
                    ticket,
                    ticket.getRequester(),
                    "network-error.png",
                    key,
                    "image/png",
                    2048L
                )
            );

        entityManager.clear();

        TicketAttachment saved = attachments
            .findByStorageKey(key)
            .orElseThrow();

        assertThat(saved.getId())
            .isEqualTo(attachment.getId());

        assertThat(saved.getFileSize())
            .isEqualTo(2048L);

        assertThat(saved.getOriginalFilename())
            .isEqualTo("network-error.png");
    }

    @Test
    void statusHistoryCanBeStored() {

        Ticket ticket = createTicket();

        history.saveAndFlush(
            new TicketStatusHistory(
                ticket,
                ticket.getRequester(),
                null,
                TicketStatus.OPEN,
                "Ticket created"
            )
        );

        entityManager.clear();

        var records =
            history.findByTicket_IdOrderByChangedAtAscIdAsc(
                ticket.getId()
            );

        assertThat(records).hasSize(1);

        assertThat(records.getFirst().getOldStatus())
            .isNull();

        assertThat(records.getFirst().getNewStatus())
            .isEqualTo(TicketStatus.OPEN);

        assertThat(records.getFirst().getChangedAt())
            .isNotNull();
    }
}