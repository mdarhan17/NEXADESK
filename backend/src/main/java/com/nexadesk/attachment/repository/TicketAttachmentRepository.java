package com.nexadesk.attachment.repository;

import com.nexadesk.attachment.entity.TicketAttachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TicketAttachmentRepository
        extends JpaRepository<TicketAttachment, Long> {

    List<TicketAttachment>
        findByTicket_IdOrderByCreatedAtAscIdAsc(Long ticketId);

    Optional<TicketAttachment>
        findByStorageKey(String storageKey);

    Optional<TicketAttachment>
        findByIdAndTicket_Id(Long id, Long ticketId);
}