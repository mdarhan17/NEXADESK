package com.nexadesk.ticket.repository;

import com.nexadesk.ticket.entity.TicketStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TicketStatusHistoryRepository
        extends JpaRepository<TicketStatusHistory, Long> {

    List<TicketStatusHistory>
        findByTicket_IdOrderByChangedAtAscIdAsc(Long ticketId);
}