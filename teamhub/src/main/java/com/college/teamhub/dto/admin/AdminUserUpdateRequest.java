package com.college.teamhub.dto.admin;

import com.college.teamhub.entity.UserRole;

import java.util.List;

public class AdminUserUpdateRequest {
    private String name;
    private String email;
    private String collegeName;
    private String course;
    private String branch;
    private String section;
    private String rollNo;
    private String bio;
    private List<Long> skillIds;
    private UserRole role;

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
    public List<Long> getSkillIds() { return skillIds; }
    public void setSkillIds(List<Long> skillIds) { this.skillIds = skillIds; }
    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
}
