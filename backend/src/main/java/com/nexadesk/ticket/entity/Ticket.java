package com.nexadesk.ticket.entity;

import com.nexadesk.common.entity.BaseEntity;
import com.nexadesk.category.entity.TicketCategory;
import com.nexadesk.sla.entity.SlaPolicy;
import com.nexadesk.team.entity.Team;
import com.nexadesk.user.entity.User;

import jakarta.persistence.*;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "tickets")
public class Ticket extends BaseEntity {

    @Column(
        name = "ticket_number",
        nullable = false,
        unique = true,
        length = 50,
        updatable = false
    )
    private String ticketNumber;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private TicketPriority priority = TicketPriority.MEDIUM;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 30)
    private TicketStatus status = TicketStatus.OPEN;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requester_id", nullable = false)
    private User requester;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_agent_id")
    private User assignedAgent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_team_id")
    private Team assignedTeam;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private TicketCategory category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sla_policy_id")
    private SlaPolicy slaPolicy;

    @Column(name = "first_response_at")
    private LocalDateTime firstResponseAt;

    @Column(name = "response_due_at")
    private LocalDateTime responseDueAt;

    @Column(name = "resolution_due_at")
    private LocalDateTime resolutionDueAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @Column(name = "sla_breached", nullable = false)
    private boolean slaBreached = false;

    @Version
    @Column(nullable = false)
    private Long version;

    protected Ticket() {
    }

    public Ticket(
            String ticketNumber,
            String title,
            String description,
            TicketPriority priority,
            User requester,
            TicketCategory category,
            SlaPolicy slaPolicy) {

        this.ticketNumber = Objects.requireNonNull(ticketNumber);
        this.title = Objects.requireNonNull(title);
        this.description = Objects.requireNonNull(description);
        this.priority = Objects.requireNonNull(priority);
        this.requester = Objects.requireNonNull(requester);
        this.category = Objects.requireNonNull(category);

        if (slaPolicy != null &&
                slaPolicy.getPriority() != priority) {

            throw new IllegalArgumentException(
                "SLA policy priority does not match ticket priority"
            );
        }

        this.slaPolicy = slaPolicy;
    }

    public void initializeSlaDeadlines() {

        if (slaPolicy == null) {
            return;
        }

        if (getCreatedAt() == null) {
            throw new IllegalStateException(
                "Ticket must be persisted before initializing SLA"
            );
        }

        if (responseDueAt != null || resolutionDueAt != null) {
            return;
        }

        responseDueAt = getCreatedAt().plusMinutes(
            slaPolicy.getResponseMinutes()
        );

        resolutionDueAt = getCreatedAt().plusMinutes(
            slaPolicy.getResolutionMinutes()
        );
    }

    public void recordFirstResponse(LocalDateTime respondedAt) {

        Objects.requireNonNull(respondedAt);

        if (firstResponseAt != null) {
            return;
        }

        if (getCreatedAt() == null ||
                respondedAt.isBefore(getCreatedAt())) {

            throw new IllegalArgumentException(
                "Invalid first response timestamp"
            );
        }

        firstResponseAt = respondedAt;
        refreshSlaBreach(respondedAt);
    }

    public boolean isSlaBreachedAt(LocalDateTime now) {

        Objects.requireNonNull(now);

        if (slaBreached) {
            return true;
        }

        LocalDateTime responseTime =
            firstResponseAt == null
                ? now
                : firstResponseAt;

        LocalDateTime resolutionTime =
            resolvedAt == null
                ? now
                : resolvedAt;

        boolean responseMissed =
            responseDueAt != null &&
            responseTime.isAfter(responseDueAt);

        boolean resolutionMissed =
            resolutionDueAt != null &&
            resolutionTime.isAfter(resolutionDueAt);

        return responseMissed || resolutionMissed;
    }

    public void refreshSlaBreach(LocalDateTime now) {
        slaBreached = isSlaBreachedAt(now);
    }

    public void updateDetails(
            String title,
            String description) {

        this.title = Objects.requireNonNull(title);
        this.description = Objects.requireNonNull(description);
    }

    public String getTicketNumber() {
        return ticketNumber;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TicketPriority getPriority() {
        return priority;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public User getRequester() {
        return requester;
    }

    public User getAssignedAgent() {
        return assignedAgent;
    }

    public Team getAssignedTeam() {
        return assignedTeam;
    }

    public TicketCategory getCategory() {
        return category;
    }

    public SlaPolicy getSlaPolicy() {
        return slaPolicy;
    }

    public LocalDateTime getFirstResponseAt() {
        return firstResponseAt;
    }

    public LocalDateTime getResponseDueAt() {
        return responseDueAt;
    }

    public LocalDateTime getResolutionDueAt() {
        return resolutionDueAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public LocalDateTime getClosedAt() {
        return closedAt;
    }

    public boolean isSlaBreached() {
        return slaBreached;
    }

    public Long getVersion() {
        return version;
    }
}