package com.nexadesk.ticket.repository;

import com.nexadesk.ticket.entity.TicketComment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TicketCommentRepository
        extends JpaRepository<TicketComment, Long> {

    List<TicketComment>
        findByTicket_IdOrderByCreatedAtAscIdAsc(Long ticketId);

    List<TicketComment>
        findByTicket_IdAndInternalFalseOrderByCreatedAtAscIdAsc(
            Long ticketId
        );

    long countByTicket_Id(Long ticketId);
}