package com.college.teamhub.service;

import com.college.teamhub.dto.TeamRequirementRequest;
import com.college.teamhub.dto.TeamRequirementResponse;
import com.college.teamhub.entity.Team;
import com.college.teamhub.entity.TeamMember;
import com.college.teamhub.entity.TeamRequirement;
import com.college.teamhub.entity.TeamRole;
import com.college.teamhub.entity.User;
import com.college.teamhub.exception.AccessDeniedException;
import com.college.teamhub.exception.ResourceNotFoundException;
import com.college.teamhub.repository.TeamMemberRepository;
import com.college.teamhub.repository.TeamRepository;
import com.college.teamhub.repository.TeamRequirementRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TeamRequirementService {

    private final TeamRequirementRepository teamRequirementRepository;
    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final RequirementMatcher requirementMatcher;
    private final AuthenticatedUserService authenticatedUserService;

    public TeamRequirementService(TeamRequirementRepository teamRequirementRepository, TeamRepository teamRepository, TeamMemberRepository teamMemberRepository, RequirementMatcher requirementMatcher, AuthenticatedUserService authenticatedUserService) {
        this.teamRequirementRepository = teamRequirementRepository;
        this.teamRepository = teamRepository;
        this.teamMemberRepository = teamMemberRepository;
        this.requirementMatcher = requirementMatcher;
        this.authenticatedUserService = authenticatedUserService;
    }

    public TeamRequirementResponse createRequirement(TeamRequirementRequest request) {
        Team team = teamRepository.findById(request.getTeamId())
                .orElseThrow(() -> new ResourceNotFoundException("Team not found"));

        User currentUser = authenticatedUserService.getCurrentUser();

        TeamMember actingMember = teamMemberRepository.findByTeamIdAndUserId(request.getTeamId(), currentUser.getId());
        if (actingMember == null || actingMember.getTeamRole() != TeamRole.LEADER) {
            throw new AccessDeniedException("Only the team leader can manage team requirements");
        }

        TeamRequirement teamRequirement = new TeamRequirement();
        teamRequirement.setTeam(team);
        teamRequirement.setRequirement(request.getRequirement());
        // Requirements are skill/role labels only; no member count is tracked.
        teamRequirement.setRequiredCount(1);

        TeamRequirement savedRequirement = teamRequirementRepository.save(teamRequirement);

        TeamRequirementResponse response = new TeamRequirementResponse();
        response.setId(savedRequirement.getId());
        response.setTeamId(savedRequirement.getTeam().getId());
        response.setRequirement(savedRequirement.getRequirement());

        return response;
    }

    public List<TeamRequirementResponse> getTeamRequirements(Long teamId) {
        List<TeamRequirement> requirements = teamRequirementRepository.findByTeamId(teamId);

        List<TeamRequirementResponse> responses = new ArrayList<>();
        for (TeamRequirement requirement : requirements) {

            TeamRequirementResponse response = new TeamRequirementResponse();
            response.setId(requirement.getId());
            response.setTeamId(requirement.getTeam().getId());
            response.setRequirement(requirement.getRequirement());

            responses.add(response);
        }

        return responses;
    }

    public TeamRequirementResponse updateRequirement(Long requirementId, TeamRequirementRequest request) {
        TeamRequirement requirement = teamRequirementRepository.findById(requirementId)
                .orElseThrow(() -> new ResourceNotFoundException("Requirement not found"));

        User currentUser = authenticatedUserService.getCurrentUser();
        TeamMember actingMember = teamMemberRepository.findByTeamIdAndUserId(requirement.getTeam().getId(), currentUser.getId());

        if (actingMember == null || actingMember.getTeamRole() != TeamRole.LEADER) {
            throw new AccessDeniedException("Only the team leader can manage team requirements");
        }

        requirement.setRequirement(request.getRequirement());
        requirement.setRequiredCount(1);

        TeamRequirement updatedRequirement = teamRequirementRepository.save(requirement);

        TeamRequirementResponse response = new TeamRequirementResponse();
        response.setId(updatedRequirement.getId());
        response.setTeamId(updatedRequirement.getTeam().getId());
        response.setRequirement(updatedRequirement.getRequirement());

        return response;
    }

    public void deleteRequirement(Long requirementId) {

        TeamRequirement requirement = teamRequirementRepository.findById(requirementId)
                .orElseThrow(() -> new ResourceNotFoundException("Requirement not found"));

        User currentUser = authenticatedUserService.getCurrentUser();
        TeamMember actingMember = teamMemberRepository.findByTeamIdAndUserId(requirement.getTeam().getId(), currentUser.getId());

        if (actingMember == null || actingMember.getTeamRole() != TeamRole.LEADER) {
            throw new AccessDeniedException("Only the team leader can manage team requirements");
        }

        teamRequirementRepository.delete(requirement);
    }

    public int getFilledCount(TeamRequirement requirement) {
        List<TeamMember> members = teamMemberRepository.findByTeamId(requirement.getTeam().getId());
        int filledCount = 0;
        for (TeamMember member : members) {
            if (requirementMatcher.matches(member.getUser(), requirement.getRequirement())) {
                filledCount++;
            }
        }

        return filledCount;
    }

    public int getRemainingCount(TeamRequirement requirement) {
        int filledCount = getFilledCount(requirement);
        return Math.max(0, requirement.getRequiredCount() - filledCount);
    }

    public List<TeamRequirement> getRequirementsForMatching(Long teamId) {
        return teamRequirementRepository.findByTeamId(teamId);
    }
}