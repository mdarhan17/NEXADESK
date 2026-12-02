package com.nexadesk.ticket.repository;

import com.nexadesk.ticket.entity.*;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface TicketRepository
        extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findByTicketNumber(String ticketNumber);

    Page<Ticket> findByRequester_Id(
        Long requesterId,
        Pageable pageable
    );

    Page<Ticket> findByAssignedAgent_Id(
        Long agentId,
        Pageable pageable
    );

    Page<Ticket> findByAssignedTeam_Id(
        Long teamId,
        Pageable pageable
    );

    Page<Ticket> findByStatus(
        TicketStatus status,
        Pageable pageable
    );

    Page<Ticket> findByPriority(
        TicketPriority priority,
        Pageable pageable
    );

    long countByStatus(TicketStatus status);

    boolean existsByTicketNumber(String ticketNumber);
}