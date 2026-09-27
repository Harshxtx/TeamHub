package com.college.teamhub.dto.admin;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class AdminTeamUpdateRequest {
    @NotBlank(message = "Team name cannot be blank")
    private String name;
    private String description;
    @NotNull(message = "Team size is required")
    @Min(value = 1, message = "Team size must be at least 1")
    private Integer teamSize;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getTeamSize() { return teamSize; }
    public void setTeamSize(Integer teamSize) { this.teamSize = teamSize; }
}
