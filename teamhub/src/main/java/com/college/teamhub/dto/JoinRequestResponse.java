package com.college.teamhub.dto;

import com.college.teamhub.entity.JoinRequestStatus;

public class JoinRequestResponse {

    private Long id;
    private Long userId;
    private String userName;
    private Long teamId;
    private String teamName;
    private JoinRequestStatus status;

    public JoinRequestResponse() {
    }

    public JoinRequestResponse(Long id, Long userId, String userName,
                               Long teamId, String teamName, JoinRequestStatus status) {
        this.id = id;
        this.userId = userId;
        this.userName = userName;
        this.teamId = teamId;
        this.teamName = teamName;
        this.status = status;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public Long getTeamId() { return teamId; }
    public void setTeamId(Long teamId) { this.teamId = teamId; }

    public String getTeamName() { return teamName; }
    public void setTeamName(String teamName) { this.teamName = teamName; }

    public JoinRequestStatus getStatus() { return status; }
    public void setStatus(JoinRequestStatus status) { this.status = status; }
}
