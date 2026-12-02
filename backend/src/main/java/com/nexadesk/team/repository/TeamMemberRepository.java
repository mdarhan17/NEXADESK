package com.nexadesk.team.repository;

import com.nexadesk.team.entity.TeamMember;
import com.nexadesk.team.entity.TeamMemberId;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeamMemberRepository
        extends JpaRepository<TeamMember, TeamMemberId> {

    List<TeamMember> findByTeam_Id(Long teamId);

    List<TeamMember> findByUser_Id(Long userId);

    boolean existsByTeam_IdAndUser_Id(
        Long teamId,
        Long userId
    );

    long countByTeam_Id(Long teamId);
}