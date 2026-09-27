package com.college.teamhub.dto;

import com.college.teamhub.entity.TeamRole;
import lombok.Data;

@Data
public class TeamMemberResponse {

    private Long userId;
    private String userName;
    private TeamRole teamRole;
}