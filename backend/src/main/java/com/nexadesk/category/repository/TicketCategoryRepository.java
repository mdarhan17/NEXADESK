package com.nexadesk.category.repository;

import com.nexadesk.category.entity.TicketCategory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TicketCategoryRepository
        extends JpaRepository<TicketCategory, Long> {

    Optional<TicketCategory> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    List<TicketCategory> findByActiveTrue();

    List<TicketCategory> findByDefaultTeam_Id(Long teamId);
}