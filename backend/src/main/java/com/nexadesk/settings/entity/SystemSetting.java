package com.nexadesk.settings.entity;

import com.nexadesk.user.entity.User;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "system_settings")
public class SystemSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
        name = "setting_key",
        nullable = false,
        unique = true,
        length = 150,
        updatable = false
    )
    private String settingKey;

    @Column(
        name = "setting_value",
        columnDefinition = "TEXT"
    )
    private String settingValue;

    @Column(length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private User updatedBy;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected SystemSetting() {}

    public SystemSetting(
            String settingKey,
            String settingValue,
            String description,
            User updatedBy) {

        if (settingKey == null ||
                settingKey.isBlank()) {

            throw new IllegalArgumentException(
                "Setting key is required"
            );
        }

        this.settingKey = settingKey;
        this.settingValue = settingValue;
        this.description = description;
        this.updatedBy = updatedBy;
    }

    @PrePersist
    @PreUpdate
    protected void updateTimestamp() {

        updatedAt = LocalDateTime.now(ZoneOffset.UTC)
            .truncatedTo(ChronoUnit.MICROS);
    }

    public void updateValue(
            String value,
            User updatedBy) {

        this.settingValue = value;
        this.updatedBy = updatedBy;
    }

    public Long getId() { return id; }

    public String getSettingKey() {
        return settingKey;
    }

    public String getSettingValue() {
        return settingValue;
    }

    public String getDescription() {
        return description;
    }

    public User getUpdatedBy() { return updatedBy; }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}