package com.nexadesk.team.entity;

import com.nexadesk.common.entity.BaseEntity;
import com.nexadesk.department.entity.Department;
import com.nexadesk.user.entity.User;

import jakarta.persistence.*;

@Entity
@Table(name = "teams")
public class Team extends BaseEntity {

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private User manager;

    @Column(nullable = false)
    private boolean active = true;

    protected Team() {
    }

    public Team(
            String name,
            String description,
            Department department,
            User manager) {

        this.name = name;
        this.description = description;
        this.department = department;
        this.manager = manager;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Department getDepartment() {
        return department;
    }

    public User getManager() {
        return manager;
    }

    public boolean isActive() {
        return active;
    }

    public void updateDetails(
            String name,
            String description,
            Department department) {

        this.name = name;
        this.description = description;
        this.department = department;
    }

    public void assignManager(User manager) {
        this.manager = manager;
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }
}