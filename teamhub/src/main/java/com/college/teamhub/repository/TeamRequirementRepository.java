package com.college.teamhub.repository;

import com.college.teamhub.entity.TeamRequirement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeamRequirementRepository extends JpaRepository<TeamRequirement, Long> {
    List<TeamRequirement> findByTeamId(Long teamId);

    void deleteByTeamId(Long teamId);
}