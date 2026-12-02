package com.nexadesk.sla.repository;

import com.nexadesk.sla.entity.SlaPolicy;
import com.nexadesk.ticket.entity.TicketPriority;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SlaPolicyRepository
        extends JpaRepository<SlaPolicy, Long> {

    Optional<SlaPolicy> findByPriority(
        TicketPriority priority
    );

    Optional<SlaPolicy> findByPriorityAndActiveTrue(
        TicketPriority priority
    );
}