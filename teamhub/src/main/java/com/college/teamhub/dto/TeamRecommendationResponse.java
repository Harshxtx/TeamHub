package com.college.teamhub.dto;

import lombok.Data;

import java.util.List;

@Data
public class TeamRecommendationResponse {
    private Long teamId;
    private String teamName;
    private String description;
    private Integer teamSize;
    private Integer memberCount;
    private boolean recommended;
    private List<String> matchedRequirements;
    private List<String> requirements;
}