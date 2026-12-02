USE nexadesk_db;

-- 1. Departments

CREATE TABLE IF NOT EXISTS departments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB;

-- 2. Users

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(191) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    phone VARCHAR(25),
    department_id BIGINT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    last_login_at DATETIME(6),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    CONSTRAINT fk_users_department
        FOREIGN KEY (department_id)
        REFERENCES departments(id)
) ENGINE=InnoDB;

-- 3. Roles

CREATE TABLE IF NOT EXISTS roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255)
) ENGINE=InnoDB;

-- 4. User roles

CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,

    PRIMARY KEY (user_id, role_id),

    FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE CASCADE,

    FOREIGN KEY (role_id)
        REFERENCES roles(id)
) ENGINE=InnoDB;

-- 5. Teams

CREATE TABLE IF NOT EXISTS teams (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500),
    department_id BIGINT,
    manager_id BIGINT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    FOREIGN KEY (department_id)
        REFERENCES departments(id),

    FOREIGN KEY (manager_id)
        REFERENCES users(id)
) ENGINE=InnoDB;

-- 6. Team members

CREATE TABLE IF NOT EXISTS team_members (
    team_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    joined_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    PRIMARY KEY (team_id, user_id),

    FOREIGN KEY (team_id)
        REFERENCES teams(id) ON DELETE CASCADE,

    FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 7. Ticket categories

CREATE TABLE IF NOT EXISTS ticket_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500),
    default_team_id BIGINT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    FOREIGN KEY (default_team_id)
        REFERENCES teams(id)
) ENGINE=InnoDB;

-- 8. SLA policies

CREATE TABLE IF NOT EXISTS sla_policies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    priority VARCHAR(20) NOT NULL UNIQUE,
    response_minutes INT NOT NULL,
    resolution_minutes INT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CHECK (priority IN (
        'LOW', 'MEDIUM', 'HIGH', 'CRITICAL'
    )),

    CHECK (response_minutes > 0),
    CHECK (resolution_minutes >= response_minutes)
) ENGINE=InnoDB;

-- 9. Tickets

CREATE TABLE IF NOT EXISTS tickets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_number VARCHAR(50) NOT NULL UNIQUE,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,

    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',

    requester_id BIGINT NOT NULL,
    assigned_agent_id BIGINT,
    assigned_team_id BIGINT,
    category_id BIGINT NOT NULL,
    sla_policy_id BIGINT,

    first_response_at DATETIME(6),
    response_due_at DATETIME(6),
    resolution_due_at DATETIME(6),
    resolved_at DATETIME(6),
    closed_at DATETIME(6),

    sla_breached BOOLEAN NOT NULL DEFAULT FALSE,
    version BIGINT NOT NULL DEFAULT 0,

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    FOREIGN KEY (requester_id)
        REFERENCES users(id),

    FOREIGN KEY (assigned_agent_id)
        REFERENCES users(id),

    FOREIGN KEY (assigned_team_id)
        REFERENCES teams(id),

    FOREIGN KEY (category_id)
        REFERENCES ticket_categories(id),

    FOREIGN KEY (sla_policy_id)
        REFERENCES sla_policies(id),

    CHECK (priority IN (
        'LOW', 'MEDIUM', 'HIGH', 'CRITICAL'
    )),

    CHECK (status IN (
        'OPEN',
        'ASSIGNED',
        'IN_PROGRESS',
        'WAITING_FOR_USER',
        'RESOLVED',
        'CLOSED',
        'REOPENED'
    )),

    INDEX idx_ticket_status (status),
    INDEX idx_ticket_priority (priority),
    INDEX idx_ticket_created (created_at),
    INDEX idx_ticket_sla (sla_breached, resolution_due_at),
    INDEX idx_ticket_agent_status (assigned_agent_id, status),
    INDEX idx_ticket_team_status (assigned_team_id, status)
) ENGINE=InnoDB;

-- 10. Ticket comments

CREATE TABLE IF NOT EXISTS ticket_comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_id BIGINT NOT NULL,
    author_id BIGINT NOT NULL,
    comment_text TEXT NOT NULL,
    is_internal BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    FOREIGN KEY (ticket_id)
        REFERENCES tickets(id),

    FOREIGN KEY (author_id)
        REFERENCES users(id),

    INDEX idx_comments_ticket_created (ticket_id, created_at)
) ENGINE=InnoDB;

-- 11. Ticket attachments

CREATE TABLE IF NOT EXISTS ticket_attachments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_id BIGINT NOT NULL,
    uploaded_by BIGINT NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    storage_key VARCHAR(500) NOT NULL UNIQUE,
    content_type VARCHAR(150),
    file_size BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    FOREIGN KEY (ticket_id)
        REFERENCES tickets(id),

    FOREIGN KEY (uploaded_by)
        REFERENCES users(id),

    CHECK (file_size >= 0)
) ENGINE=InnoDB;

-- 12. Ticket status history

CREATE TABLE IF NOT EXISTS ticket_status_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_id BIGINT NOT NULL,
    changed_by BIGINT NOT NULL,
    old_status VARCHAR(30),
    new_status VARCHAR(30) NOT NULL,
    remarks VARCHAR(1000),
    changed_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    FOREIGN KEY (ticket_id)
        REFERENCES tickets(id),

    FOREIGN KEY (changed_by)
        REFERENCES users(id),

    INDEX idx_history_ticket_date (ticket_id, changed_at)
) ENGINE=InnoDB;

-- 13. Notifications

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    ticket_id BIGINT,
    title VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    notification_type VARCHAR(50) NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    read_at DATETIME(6),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    FOREIGN KEY (user_id)
        REFERENCES users(id),

    FOREIGN KEY (ticket_id)
        REFERENCES tickets(id),

    INDEX idx_notification_user_read (user_id, is_read)
) ENGINE=InnoDB;

-- 14. Audit logs

CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    actor_id BIGINT,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id VARCHAR(100),
    details JSON,
    ip_address VARCHAR(45),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    FOREIGN KEY (actor_id)
        REFERENCES users(id),

    INDEX idx_audit_created (created_at),
    INDEX idx_audit_entity (entity_type, entity_id)
) ENGINE=InnoDB;

-- 15. Refresh tokens

CREATE TABLE IF NOT EXISTS refresh_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token_hash CHAR(64)
        CHARACTER SET ascii COLLATE ascii_bin
        NOT NULL UNIQUE,

    expires_at DATETIME(6) NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    revoked_at DATETIME(6),

    FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE CASCADE,

    INDEX idx_refresh_expiry (expires_at)
) ENGINE=InnoDB;

-- 16. System settings

CREATE TABLE IF NOT EXISTS system_settings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    setting_key VARCHAR(150) NOT NULL UNIQUE,
    setting_value TEXT,
    description VARCHAR(500),
    updated_by BIGINT,
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    FOREIGN KEY (updated_by)
        REFERENCES users(id)
) ENGINE=InnoDB;

-- Insert default roles without creating duplicates

INSERT INTO roles (name, description)
SELECT 'ADMIN', 'System administrator'
WHERE NOT EXISTS (
    SELECT 1 FROM roles WHERE name = 'ADMIN'
);

INSERT INTO roles (name, description)
SELECT 'EMPLOYEE', 'Creates and manages own tickets'
WHERE NOT EXISTS (
    SELECT 1 FROM roles WHERE name = 'EMPLOYEE'
);

INSERT INTO roles (name, description)
SELECT 'SUPPORT_AGENT', 'Handles assigned support tickets'
WHERE NOT EXISTS (
    SELECT 1 FROM roles WHERE name = 'SUPPORT_AGENT'
);

INSERT INTO roles (name, description)
SELECT 'MANAGER', 'Manages support teams and assignments'
WHERE NOT EXISTS (
    SELECT 1 FROM roles WHERE name = 'MANAGER'
);