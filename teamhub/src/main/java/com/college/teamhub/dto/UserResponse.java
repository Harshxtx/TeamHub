package com.college.teamhub.dto;

import java.util.List;
import com.college.teamhub.entity.UserRole;

public class UserResponse {

    private Long id;
    private String name;
    private String email;
    private String collegeName;
    private String course;
    private String branch;
    private String section;
    private String rollNo;
    private String bio;
    private List<SkillResponse> skills;
    private UserRole role;

    public UserResponse() {}
    public UserResponse(Long id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }

    public void setEmail(String email) { this.email = email; }

    public String getCollegeName() { return collegeName; }
    public void setCollegeName(String collegeName) { this.collegeName = collegeName; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }

    public String getSection() { return section; }
    public void setSection(String section) { this.section = section; }

    public String getRollNo() { return rollNo; }
    public void setRollNo(String rollNo) { this.rollNo = rollNo; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public List<SkillResponse> getSkills() { return skills; }
    public void setSkills(List<SkillResponse> skills) { this.skills = skills; }

    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
}