package com.college.teamhub.controller;

import com.college.teamhub.dto.TeamMemberResponse;
import com.college.teamhub.service.TeamMemberService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class TeamMemberController {

    private final TeamMemberService teamMemberService;

    public TeamMemberController(TeamMemberService teamMemberService) {
        this.teamMemberService = teamMemberService;
    }

    @GetMapping("/teams/{teamId}/members")
    public List<TeamMemberResponse> getTeamMembers(@PathVariable Long teamId) {
        return teamMemberService.getTeamMembers(teamId);
    }

    @DeleteMapping("/teams/{teamId}/leave")
    public void leaveTeam(@PathVariable Long teamId) {
        teamMemberService.leaveTeam(teamId);
    }

    @DeleteMapping("/teams/{teamId}/members/{userId}")
    public void removeMember(@PathVariable Long teamId, @PathVariable Long userId) {
        teamMemberService.removeMember(teamId, userId);
    }
}