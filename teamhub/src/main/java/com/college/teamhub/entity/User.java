package com.college.teamhub.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
public class User {
    @Id
    @GeneratedValue
    private Long id;
    private String name;
    private String email;
    private String password;
    private String collegeName;
    private String course;
    private String branch;
    private String section;
    private String rollNo;
    private String bio;

    @Enumerated(EnumType.STRING)
    private UserRole role;

    @ManyToMany
    private List<Skill> skills = new ArrayList<>();

    public User() {}
    public User(Long id, String name, String email, String password, UserRole role,  String collegeName, String course, String branch, String section, String rollNo, String bio) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.collegeName = collegeName;
        this.course = course;
        this.branch = branch;
        this.section = section;
        this.rollNo = rollNo;
        this.bio = bio;
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() {  return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return this.email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return this.password; }
    public void setPassword(String password) { this.password = password; }

    public List<Skill> getSkills() { return this.skills; }
    public void setSkills(List<Skill> skills) { this.skills = skills; }

    public UserRole getRole() { return this.role; }
    public void setRole(UserRole role) { this.role = role; }

    public String getCollegeName() { return this.collegeName; }
    public void setCollegeName(String collegeName) { this.collegeName = collegeName; }

    public String getCourse() { return this.course; }
    public void setCourse(String course) { this.course = course; }

    public String getBranch() { return this.branch; }
    public void setBranch(String branch) { this.branch = branch; }

    public String getSection() { return this.section; }
    public void setSection(String section) { this.section = section; }

    public String getRollNo() { return this.rollNo; }
    public void setRollNo(String rollNo) { this.rollNo = rollNo; }

    public String getBio() { return this.bio; }
    public void setBio(String bio) { this.bio = bio; }
}
