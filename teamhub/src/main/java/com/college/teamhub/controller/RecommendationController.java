package com.college.teamhub.controller;

import com.college.teamhub.dto.TeamRecommendationResponse;
import com.college.teamhub.service.RecommendationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class RecommendationController {

    private final RecommendationService recommendationService;
    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping("/users/{userId}/recommended-teams")
    public List<TeamRecommendationResponse> getRecommendedTeams(@PathVariable Long userId) {
        return recommendationService.getRecommendedTeams(userId);
    }
}