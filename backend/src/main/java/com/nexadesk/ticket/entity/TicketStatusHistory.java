package com.nexadesk.ticket.entity;

import com.nexadesk.user.entity.User;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Objects;

@Entity
@Table(name = "ticket_status_history")
public class TicketStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "changed_by", nullable = false)
    private User changedBy;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "old_status", length = 30)
    private TicketStatus oldStatus;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "new_status",
            nullable = false, length = 30)
    private TicketStatus newStatus;

    @Column(length = 1000)
    private String remarks;

    @Column(name = "changed_at",
            nullable = false, updatable = false)
    private LocalDateTime changedAt;

    protected TicketStatusHistory() {}

    public TicketStatusHistory(
            Ticket ticket,
            User changedBy,
            TicketStatus oldStatus,
            TicketStatus newStatus,
            String remarks) {

        this.ticket = Objects.requireNonNull(ticket);
        this.changedBy = Objects.requireNonNull(changedBy);
        this.oldStatus = oldStatus;
        this.newStatus = Objects.requireNonNull(newStatus);
        this.remarks = remarks;
    }

    @PrePersist
    protected void onCreate() {
        changedAt = LocalDateTime.now(ZoneOffset.UTC);
    }

    public Long getId() { return id; }

    public Ticket getTicket() { return ticket; }

    public User getChangedBy() { return changedBy; }

    public TicketStatus getOldStatus() { return oldStatus; }

    public TicketStatus getNewStatus() { return newStatus; }

    public String getRemarks() { return remarks; }

    public LocalDateTime getChangedAt() { return changedAt; }
}