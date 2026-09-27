package com.college.teamhub.controller;

import com.college.teamhub.dto.TeamRequest;
import com.college.teamhub.dto.TeamResponse;
import com.college.teamhub.service.TeamService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class TeamController {
    private final TeamService teamService;
    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    @PostMapping("/teams")
    public TeamResponse createTeam(@Valid @RequestBody TeamRequest teamRequest) {
        return teamService.createTeam(teamRequest);
    }

    @GetMapping("/teams")
    public List<TeamResponse> getAllTeams() {
        return teamService.getAllTeams();
    }

    @PutMapping("/teams/{teamId}")
    public TeamResponse updateTeam(@PathVariable Long teamId, @Valid @RequestBody TeamRequest teamRequest) {
        return teamService.updateTeam(teamId, teamRequest);
    }

    @DeleteMapping("/teams/{teamId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTeam(@PathVariable Long teamId) {
        teamService.deleteTeam(teamId);
    }

    @GetMapping("/my-team")
    public TeamResponse getMyTeam() {
        return teamService.getMyTeam();
    }

    @GetMapping("/teams/{teamId}")
    public TeamResponse getTeamById(@PathVariable Long teamId) {
        return teamService.getTeamById(teamId);
    }
}