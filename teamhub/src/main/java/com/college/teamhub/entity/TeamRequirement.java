package com.college.teamhub.entity;

import jakarta.persistence.*;

@Entity
public class TeamRequirement {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne
    private Team team;
    private String requirement;
    private int requiredCount;

    public TeamRequirement() {}
    public TeamRequirement(Long id, Team team, String requirement, int requiredCount) {
        this.id = id;
        this.team = team;
        this.requirement = requirement;
        this.requiredCount = requiredCount;
    }
    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public Team getTeam() { return team; }

    public void setTeam(Team team) { this.team = team; }

    public String getRequirement() { return requirement; }

    public void setRequirement(String requirement) { this.requirement = requirement; }

    public int getRequiredCount() { return requiredCount; }

    public void setRequiredCount(int requiredCount) { this.requiredCount = requiredCount; }
}