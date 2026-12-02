package com.nexadesk.audit.repository;

import com.nexadesk.audit.entity.AuditLog;

import org.springframework.data.repository.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface AuditLogRepository
        extends Repository<AuditLog, Long> {

    AuditLog save(AuditLog auditLog);

    Optional<AuditLog> findById(Long id);

    Page<AuditLog> findAll(Pageable pageable);

    Page<AuditLog>
        findByActor_IdOrderByCreatedAtDescIdDesc(
            Long actorId,
            Pageable pageable
        );

    Page<AuditLog>
        findByActionOrderByCreatedAtDescIdDesc(
            String action,
            Pageable pageable
        );

    Page<AuditLog>
        findByEntityTypeAndEntityIdOrderByCreatedAtDescIdDesc(
            String entityType,
            String entityId,
            Pageable pageable
        );
}