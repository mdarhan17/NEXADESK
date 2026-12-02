package com.nexadesk.ticket.entity;

import com.nexadesk.user.entity.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Objects;

@Entity
@Table(name = "ticket_comments")
public class TicketComment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Column(name = "comment_text",
            nullable = false,
            columnDefinition = "TEXT")
    private String commentText;

    @Column(name = "is_internal", nullable = false)
    private boolean internal;

    @Column(name = "created_at",
            nullable = false,
            updatable = false)
    private LocalDateTime createdAt;

    protected TicketComment() {}

    public TicketComment(
            Ticket ticket,
            User author,
            String commentText,
            boolean internal) {

        this.ticket = Objects.requireNonNull(ticket);
        this.author = Objects.requireNonNull(author);

        if (commentText == null || commentText.isBlank()) {
            throw new IllegalArgumentException(
                "Comment cannot be empty"
            );
        }

        this.commentText = commentText;
        this.internal = internal;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now(ZoneOffset.UTC);
    }

    public Long getId() { return id; }

    public Ticket getTicket() { return ticket; }

    public User getAuthor() { return author; }

    public String getCommentText() { return commentText; }

    public boolean isInternal() { return internal; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}