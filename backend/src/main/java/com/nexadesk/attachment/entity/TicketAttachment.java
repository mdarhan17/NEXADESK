package com.nexadesk.attachment.entity;

import com.nexadesk.ticket.entity.Ticket;
import com.nexadesk.user.entity.User;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Objects;

@Entity
@Table(name = "ticket_attachments")
public class TicketAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uploaded_by", nullable = false)
    private User uploadedBy;

    @Column(name = "original_filename",
            nullable = false, length = 255)
    private String originalFilename;

    @Column(name = "storage_key",
            nullable = false, unique = true, length = 500)
    private String storageKey;

    @Column(name = "content_type", length = 150)
    private String contentType;

    @Column(name = "file_size", nullable = false)
    private long fileSize;

    @Column(name = "created_at",
            nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected TicketAttachment() {}

    public TicketAttachment(
            Ticket ticket,
            User uploadedBy,
            String originalFilename,
            String storageKey,
            String contentType,
            long fileSize) {

        if (fileSize < 0) {
            throw new IllegalArgumentException(
                "Invalid file size"
            );
        }

        this.ticket = Objects.requireNonNull(ticket);
        this.uploadedBy = Objects.requireNonNull(uploadedBy);
        this.originalFilename =
            Objects.requireNonNull(originalFilename);
        this.storageKey = Objects.requireNonNull(storageKey);
        this.contentType = contentType;
        this.fileSize = fileSize;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now(ZoneOffset.UTC);
    }

    public Long getId() { return id; }

    public Ticket getTicket() { return ticket; }

    public User getUploadedBy() { return uploadedBy; }

    public String getOriginalFilename() {
        return originalFilename;
    }

    public String getStorageKey() { return storageKey; }

    public String getContentType() { return contentType; }

    public long getFileSize() { return fileSize; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}