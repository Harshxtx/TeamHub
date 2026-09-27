package com.college.teamhub.dto;

import java.util.List;

public class TeamResponse {
    private Long id;
    private String name;
    private String description;
    private Integer teamSize;
    private Long leaderId;
    private String leaderName;
    private Integer memberCount;
    private List<String> requirements;

    public TeamResponse() {}

    public TeamResponse(Long id, String name, String description, Integer teamSize,
                        Long leaderId, String leaderName, Integer memberCount, List<String> requirements) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.teamSize = teamSize;
        this.leaderId = leaderId;
        this.leaderName = leaderName;
        this.memberCount = memberCount;
        this.requirements = requirements;
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getTeamSize() { return teamSize; }
    public void setTeamSize(Integer teamSize) { this.teamSize = teamSize; }
    public Long getLeaderId() { return leaderId; }
    public void setLeaderId(Long leaderId) { this.leaderId = leaderId; }
    public String getLeaderName() { return leaderName; }
    public void setLeaderName(String leaderName) { this.leaderName = leaderName; }
    public Integer getMemberCount() { return memberCount; }
    public void setMemberCount(Integer memberCount) { this.memberCount = memberCount; }
    public List<String> getRequirements() { return requirements; }
    public void setRequirements(List<String> requirements) { this.requirements = requirements; }
}
