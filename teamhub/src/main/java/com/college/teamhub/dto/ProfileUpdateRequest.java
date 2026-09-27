package com.college.teamhub.dto;

import lombok.Data;

import java.util.List;

@Data
public class ProfileUpdateRequest {
    private String name;
    private String collegeName;
    private String course;
    private String branch;
    private String section;
    private String rollNo;
    private String bio;

    private List<Long> skillIds;
}