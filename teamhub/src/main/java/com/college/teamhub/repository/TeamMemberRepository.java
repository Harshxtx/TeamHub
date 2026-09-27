package com.college.teamhub.repository;

import com.college.teamhub.entity.TeamMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {
    List<TeamMember> findByTeamId(Long teamId);

    boolean existsByUserId(Long userId);

    TeamMember findByTeamIdAndUserId(Long teamId, Long userId);

    Optional<TeamMember> findFirstByUserId(Long userId);

    void deleteByTeamId(Long teamId);
}
