package com.college.teamhub.service;

import com.college.teamhub.dto.TeamMemberResponse;
import com.college.teamhub.entity.TeamMember;
import com.college.teamhub.entity.TeamRole;
import com.college.teamhub.entity.User;
import com.college.teamhub.exception.AccessDeniedException;
import com.college.teamhub.exception.BadRequestException;
import com.college.teamhub.exception.ResourceNotFoundException;
import com.college.teamhub.repository.TeamMemberRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TeamMemberService {
    private final TeamMemberRepository teamMemberRepository;
    private final AuthenticatedUserService authenticatedUserService;

    public TeamMemberService(TeamMemberRepository teamMemberRepository, AuthenticatedUserService authenticatedUserService) {
        this.teamMemberRepository = teamMemberRepository;
        this.authenticatedUserService = authenticatedUserService;
    }

    public List<TeamMemberResponse> getTeamMembers(Long teamId) {
        List<TeamMemberResponse> responses = new ArrayList<>();
        for (TeamMember member : teamMemberRepository.findByTeamId(teamId)) {
            TeamMemberResponse response = new TeamMemberResponse();
            response.setUserId(member.getUser().getId());
            response.setUserName(member.getUser().getName());
            response.setTeamRole(member.getTeamRole());
            responses.add(response);
        }
        return responses;
    }

    public void leaveTeam(Long teamId) {
        User currentUser = authenticatedUserService.getCurrentUser();
        TeamMember member = teamMemberRepository.findByTeamIdAndUserId(teamId, currentUser.getId());

        if (member == null) {
            throw new ResourceNotFoundException("You are not a member of this team");
        }

        if (member.getTeamRole() == TeamRole.LEADER) {
            throw new BadRequestException("The team leader cannot leave the team. Delete the team instead.");
        }

        teamMemberRepository.delete(member);
    }

    public void removeMember(Long teamId, Long userId) {
        User currentUser = authenticatedUserService.getCurrentUser();
        TeamMember leader = teamMemberRepository.findByTeamIdAndUserId(teamId, currentUser.getId());
        if (leader == null || leader.getTeamRole() != TeamRole.LEADER) {
            throw new AccessDeniedException("Only the team leader can remove members");
        }
        TeamMember member = teamMemberRepository.findByTeamIdAndUserId(teamId, userId);
        if (member == null) throw new ResourceNotFoundException("Team member not found");
        if (member.getTeamRole() == TeamRole.LEADER) {
            throw new BadRequestException("The team leader cannot be removed from the team");
        }
        teamMemberRepository.delete(member);
    }
}
