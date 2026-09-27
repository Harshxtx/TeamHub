package com.college.teamhub.service;

import com.college.teamhub.entity.TeamMember;
import com.college.teamhub.entity.TeamRole;
import com.college.teamhub.exception.AccessDeniedException;
import com.college.teamhub.exception.BadRequestException;
import com.college.teamhub.exception.ResourceNotFoundException;
import com.college.teamhub.repository.TeamMemberRepository;
import com.college.teamhub.dto.TeamRequest;
import com.college.teamhub.dto.TeamResponse;
import com.college.teamhub.entity.Team;
import com.college.teamhub.entity.User;
import com.college.teamhub.repository.TeamRepository;
import com.college.teamhub.repository.TeamRequirementRepository;
import com.college.teamhub.repository.JoinRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class TeamService {
    private final TeamRepository teamRepository;
    private final AuthenticatedUserService authenticatedUserService;
    private final TeamMemberRepository teamMemberRepository;
    private final TeamRequirementRepository teamRequirementRepository;
    private final JoinRequestRepository joinRequestRepository;

    public TeamService(
            TeamRepository teamRepository,
            AuthenticatedUserService authenticatedUserService,
            TeamMemberRepository teamMemberRepository,
            TeamRequirementRepository teamRequirementRepository,
            JoinRequestRepository joinRequestRepository
    ) {
        this.teamRepository = teamRepository;
        this.authenticatedUserService = authenticatedUserService;
        this.teamMemberRepository = teamMemberRepository;
        this.teamRequirementRepository = teamRequirementRepository;
        this.joinRequestRepository = joinRequestRepository;
    }

    public TeamResponse createTeam(TeamRequest teamRequest) {
        User creator = authenticatedUserService.getCurrentUser();

        // A student can belong to only one team in the current TeamHub design.
        if (teamMemberRepository.existsByUserId(creator.getId())) {
            throw new BadRequestException("You are already a member of a team");
        }

        Team team = new Team();
        team.setName(teamRequest.getName());
        team.setDescription(teamRequest.getDescription());
        team.setLeader(creator);
        team.setTeamSize(teamRequest.getTeamSize());

        Team savedTeam = teamRepository.save(team);

        TeamMember leader = new TeamMember();
        leader.setTeam(savedTeam);
        leader.setUser(creator);
        leader.setTeamRole(TeamRole.LEADER);
        teamMemberRepository.save(leader);

        return toResponse(savedTeam);
    }

    public TeamResponse updateTeam(Long teamId, TeamRequest teamRequest) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found"));

        User currentUser = authenticatedUserService.getCurrentUser();
        TeamMember teamMember = teamMemberRepository.findByTeamIdAndUserId(teamId, currentUser.getId());

        if (teamMember == null || teamMember.getTeamRole() != TeamRole.LEADER) {
            throw new AccessDeniedException("Only the team leader can update the team");
        }

        int currentMemberCount = teamMemberRepository.findByTeamId(teamId).size();
        if (teamRequest.getTeamSize() < currentMemberCount) {
            throw new BadRequestException("Team size cannot be smaller than the current number of members");
        }

        team.setName(teamRequest.getName());
        team.setDescription(teamRequest.getDescription());
        team.setTeamSize(teamRequest.getTeamSize());

        return toResponse(teamRepository.save(team));
    }

    @Transactional
    public void deleteTeam(Long teamId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found"));

        User currentUser = authenticatedUserService.getCurrentUser();
        TeamMember teamMember = teamMemberRepository.findByTeamIdAndUserId(teamId, currentUser.getId());

        if (teamMember == null || teamMember.getTeamRole() != TeamRole.LEADER) {
            throw new AccessDeniedException("Only the team leader can delete the team");
        }

        joinRequestRepository.deleteByTeamId(teamId);
        teamRequirementRepository.deleteByTeamId(teamId);
        teamMemberRepository.deleteByTeamId(teamId);
        teamRepository.delete(team);
    }

    public List<TeamResponse> getAllTeams() {
        User currentUser = authenticatedUserService.getCurrentUser();

        List<TeamResponse> responses = new ArrayList<>();

        for (Team team : teamRepository.findAll()) {
            // Discover should show teams the current user can actually join.
            // A user's own team is already their team, so it should not appear here.
            if (teamMemberRepository.findByTeamIdAndUserId(team.getId(), currentUser.getId()) != null) {
                continue;
            }

            responses.add(toResponse(team));
        }

        return responses;
    }

    public TeamResponse getTeamById(Long teamId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found"));

        return toResponse(team);
    }

    public TeamResponse getMyTeam() {
        User currentUser = authenticatedUserService.getCurrentUser();

        TeamMember membership = teamMemberRepository.findFirstByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("You are not a member of a team"));

        return toResponse(membership.getTeam());
    }

    private TeamResponse toResponse(Team team) {
        TeamResponse response = new TeamResponse();
        response.setId(team.getId());
        response.setName(team.getName());
        response.setDescription(team.getDescription());
        response.setTeamSize(team.getTeamSize());
        response.setLeaderId(team.getLeader().getId());
        response.setLeaderName(team.getLeader().getName());
        response.setMemberCount(teamMemberRepository.findByTeamId(team.getId()).size());
        List<String> requirements = new ArrayList<>();
        for (var requirement : teamRequirementRepository.findByTeamId(team.getId())) {
            requirements.add(requirement.getRequirement());
        }
        response.setRequirements(requirements);
        return response;
    }
}
