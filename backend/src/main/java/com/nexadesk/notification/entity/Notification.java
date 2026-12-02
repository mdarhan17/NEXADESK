package com.nexadesk.notification.entity;

import com.nexadesk.ticket.entity.Ticket;
import com.nexadesk.user.entity.User;

import jakarta.persistence.*;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id")
    private Ticket ticket;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(
        name = "notification_type",
        nullable = false,
        length = 50
    )
    private NotificationType notificationType;

    @Column(name = "is_read", nullable = false)
    private boolean read = false;

    @Column(name = "read_at")
    private LocalDateTime readAt;

    @Column(
        name = "created_at",
        nullable = false,
        updatable = false
    )
    private LocalDateTime createdAt;

    protected Notification() {}

    public Notification(
            User user,
            Ticket ticket,
            String title,
            String message,
            NotificationType notificationType) {

        this.user = Objects.requireNonNull(user);
        this.ticket = ticket;

        if (title == null || title.isBlank() ||
                message == null || message.isBlank()) {

            throw new IllegalArgumentException(
                "Notification title and message are required"
            );
        }

        this.title = title;
        this.message = message;
        this.notificationType =
            Objects.requireNonNull(notificationType);
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now(ZoneOffset.UTC)
            .truncatedTo(ChronoUnit.MICROS);
    }

    public void markAsRead() {

        if (!read) {
            read = true;
            readAt = LocalDateTime.now(ZoneOffset.UTC)
                .truncatedTo(ChronoUnit.MICROS);
        }
    }

    public void markAsUnread() {
        read = false;
        readAt = null;
    }

    public Long getId() { return id; }

    public User getUser() { return user; }

    public Ticket getTicket() { return ticket; }

    public String getTitle() { return title; }

    public String getMessage() { return message; }

    public NotificationType getNotificationType() {
        return notificationType;
    }

    public boolean isRead() { return read; }

    public LocalDateTime getReadAt() { return readAt; }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}