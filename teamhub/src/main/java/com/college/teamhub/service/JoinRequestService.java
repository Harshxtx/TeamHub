package com.college.teamhub.service;

import com.college.teamhub.dto.JoinRequestRequest;
import com.college.teamhub.dto.JoinRequestResponse;
import com.college.teamhub.entity.*;
import com.college.teamhub.exception.AccessDeniedException;
import com.college.teamhub.exception.BadRequestException;
import com.college.teamhub.exception.ResourceNotFoundException;
import com.college.teamhub.repository.JoinRequestRepository;
import com.college.teamhub.repository.TeamMemberRepository;
import com.college.teamhub.repository.TeamRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JoinRequestService {

    private final JoinRequestRepository joinRequestRepository;
    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final AuthenticatedUserService authenticatedUserService;

    public JoinRequestService(JoinRequestRepository joinRequestRepository, TeamRepository teamRepository, TeamMemberRepository teamMemberRepository, AuthenticatedUserService authenticatedUserService) {
        this.joinRequestRepository = joinRequestRepository;
        this.teamRepository = teamRepository;
        this.teamMemberRepository = teamMemberRepository;
        this.authenticatedUserService = authenticatedUserService;
    }

    public JoinRequestResponse createJoinRequest(JoinRequestRequest request){
        Team team = teamRepository.findById(request.getTeamId())
                .orElseThrow(() -> new ResourceNotFoundException("Team not found"));

        User user = authenticatedUserService.getCurrentUser();

        if (teamMemberRepository.existsByUserId(user.getId())) {
            throw new BadRequestException("User is already a member of a team");
        }
        if (joinRequestRepository.existsByUserIdAndTeamIdAndStatus(
                user.getId(),
                request.getTeamId(),
                JoinRequestStatus.PENDING)) {

            throw new BadRequestException("Join request is already pending");
        }

        JoinRequest joinRequest = new JoinRequest();
        joinRequest.setTeam(team);
        joinRequest.setUser(user);
        joinRequest.setStatus(JoinRequestStatus.PENDING);

        return toResponse(joinRequestRepository.save(joinRequest));
    }

    public JoinRequestResponse acceptJoinRequest(Long requestId) {
        JoinRequest joinRequest = joinRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Join request not found"));

        if (joinRequest.getStatus() != JoinRequestStatus.PENDING) {
            throw new BadRequestException("Join request is not pending");
        }

        User user = joinRequest.getUser();
        Team team = joinRequest.getTeam();

        User actingUser = authenticatedUserService.getCurrentUser();
        TeamMember actingMember = teamMemberRepository.findByTeamIdAndUserId(team.getId(),actingUser.getId());

        if (actingMember == null || actingMember.getTeamRole() != TeamRole.LEADER) {
            throw new AccessDeniedException("Only the team leader can accept join requests");
        }

        if (teamMemberRepository.existsByUserId(user.getId())) {
            throw new BadRequestException("User is already a member of a team");
        }

        int currentMemberCount = teamMemberRepository.findByTeamId(team.getId()).size();
        if (team.getTeamSize() != null && currentMemberCount >= team.getTeamSize()) {
            throw new BadRequestException("Team is already full");
        }

        TeamMember teamMember = new TeamMember();
        teamMember.setUser(user);
        teamMember.setTeam(team);
        teamMember.setTeamRole(TeamRole.MEMBER);
        teamMemberRepository.save(teamMember);
        joinRequest.setStatus(JoinRequestStatus.ACCEPTED);

        return toResponse(joinRequestRepository.save(joinRequest));
    }

    public JoinRequestResponse rejectJoinRequest(Long requestId) {
        JoinRequest joinRequest = joinRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Join request not found"));

        if (joinRequest.getStatus() != JoinRequestStatus.PENDING) {
            throw new BadRequestException("Join request is not pending");
        }

        Team team = joinRequest.getTeam();
        User actingUser = authenticatedUserService.getCurrentUser();
        TeamMember actingMember = teamMemberRepository.findByTeamIdAndUserId(team.getId(), actingUser.getId());

        if (actingMember == null || actingMember.getTeamRole() != TeamRole.LEADER) {
            throw new AccessDeniedException("Only the team leader can reject join requests");
        }
        joinRequest.setStatus(JoinRequestStatus.REJECTED);

        return toResponse(joinRequestRepository.save(joinRequest));
    }


    public List<JoinRequestResponse> getMyRequests() {
        User currentUser = authenticatedUserService.getCurrentUser();
        List<JoinRequest> requests = joinRequestRepository.findByUserIdOrderByIdDesc(currentUser.getId());

        List<JoinRequestResponse> responses = new java.util.ArrayList<>();
        for (JoinRequest request : requests) {
            responses.add(toResponse(request));
        }
        return responses;
    }

    public List<JoinRequestResponse> getPendingRequests(Long teamId) {
        User actingUser = authenticatedUserService.getCurrentUser();

        TeamMember actingMember = teamMemberRepository.findByTeamIdAndUserId(teamId, actingUser.getId());

        if (actingMember == null || actingMember.getTeamRole() != TeamRole.LEADER) {
            throw new AccessDeniedException("Only the team leader can view join requests");
        }

        List<JoinRequest> requests = joinRequestRepository.findByTeamIdAndStatus(teamId, JoinRequestStatus.PENDING);
        List<JoinRequestResponse> responses = new java.util.ArrayList<>();

        for (JoinRequest request : requests) {
            responses.add(new JoinRequestResponse(
                    request.getId(),
                    request.getUser().getId(),
                    request.getUser().getName(),
                    request.getTeam().getId(),
                    request.getTeam().getName(),
                    request.getStatus()
            ));
        }

        return responses;
    }

    public void deleteRequest(Long requestId) {
        JoinRequest request = joinRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Join request not found"));
        User currentUser = authenticatedUserService.getCurrentUser();
        boolean requester = request.getUser().getId().equals(currentUser.getId());
        TeamMember member = teamMemberRepository.findByTeamIdAndUserId(request.getTeam().getId(), currentUser.getId());
        boolean leader = member != null && member.getTeamRole() == TeamRole.LEADER;
        if (!requester && !leader) throw new AccessDeniedException("You cannot remove this join request");
        joinRequestRepository.delete(request);
    }

    private JoinRequestResponse toResponse(JoinRequest request) {
        return new JoinRequestResponse(
                request.getId(),
                request.getUser().getId(),
                request.getUser().getName(),
                request.getTeam().getId(),
                request.getTeam().getName(),
                request.getStatus()
        );
    }
}
