package com.college.teamhub.controller;

import com.college.teamhub.dto.TeamRequirementRequest;
import com.college.teamhub.dto.TeamRequirementResponse;
import com.college.teamhub.service.TeamRequirementService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class TeamRequirementController {
    private final TeamRequirementService teamRequirementService;

    public TeamRequirementController(TeamRequirementService teamRequirementService) {
        this.teamRequirementService = teamRequirementService;
    }

    @PostMapping("/team-requirements")
    public TeamRequirementResponse createRequirement(@RequestBody TeamRequirementRequest request) {
        return teamRequirementService.createRequirement(request);
    }

    @GetMapping("/teams/{teamId}/requirements")
    public List<TeamRequirementResponse> getTeamRequirements(@PathVariable Long teamId) {

        return teamRequirementService.getTeamRequirements(teamId);
    }

    @PutMapping("/team-requirements/{requirementId}")
    public TeamRequirementResponse updateRequirement(@PathVariable Long requirementId, @RequestBody TeamRequirementRequest request) {
        return teamRequirementService.updateRequirement(requirementId, request);
    }

    @DeleteMapping("/team-requirements/{requirementId}")
    public void deleteRequirement(@PathVariable Long requirementId) {
        teamRequirementService.deleteRequirement(requirementId);
    }
}