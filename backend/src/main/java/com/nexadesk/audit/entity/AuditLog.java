package com.nexadesk.audit.entity;

import com.nexadesk.user.entity.User;

import jakarta.persistence.*;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Objects;

@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id", updatable = false)
    private User actor;

    @Column(nullable = false, length = 100, updatable = false)
    private String action;

    @Column(
        name = "entity_type",
        nullable = false,
        length = 100,
        updatable = false
    )
    private String entityType;

    @Column(name = "entity_id", length = 100, updatable = false)
    private String entityId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "JSON", updatable = false)
    private Map<String, String> details;

    @Column(name = "ip_address", length = 45, updatable = false)
    private String ipAddress;

    @Column(
        name = "created_at",
        nullable = false,
        updatable = false
    )
    private LocalDateTime createdAt;

    protected AuditLog() {}

    public AuditLog(
            User actor,
            String action,
            String entityType,
            String entityId,
            Map<String, String> details,
            String ipAddress) {

        this.actor = actor;
        this.action = Objects.requireNonNull(action);
        this.entityType = Objects.requireNonNull(entityType);
        this.entityId = entityId;
        this.details = details == null
            ? null
            : Map.copyOf(details);
        this.ipAddress = ipAddress;
    }

    @PrePersist
    protected void onCreate() {

        createdAt = LocalDateTime.now(ZoneOffset.UTC)
            .truncatedTo(ChronoUnit.MICROS);
    }

    public Long getId() { return id; }

    public User getActor() { return actor; }

    public String getAction() { return action; }

    public String getEntityType() { return entityType; }

    public String getEntityId() { return entityId; }

    public Map<String, String> getDetails() {

        return details == null
            ? null
            : Map.copyOf(details);
    }

    public String getIpAddress() { return ipAddress; }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}