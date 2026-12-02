package com.nexadesk.team.repository;

import com.nexadesk.team.entity.Team;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeamRepository
        extends JpaRepository<Team, Long> {

    Optional<Team> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    List<Team> findByActiveTrue();

    List<Team> findByDepartment_Id(Long departmentId);

    List<Team> findByManager_Id(Long managerId);
}