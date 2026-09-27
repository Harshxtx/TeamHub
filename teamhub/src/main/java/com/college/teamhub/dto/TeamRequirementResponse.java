package com.college.teamhub.dto;

import lombok.Data;

@Data
public class TeamRequirementResponse {
    private Long id;
    private Long teamId;
    private String requirement;
}
