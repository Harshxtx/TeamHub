package com.college.teamhub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class UserRequest {

    @NotBlank(message = "Name cannot be blank")
    private String name;

    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password cannot be blank")
    @Size(min = 6, message = "Password must be at least 6 characters long")
    private String password;

    private String collegeName;
    private String course;
    private String branch;
    private String section;
    private String rollNo;
    private String bio;

    private List<Long> skillIds;

    public UserRequest() {}
    public UserRequest(String name, String email, String password,  List<Long> skillIds, String collegeName, String course, String branch, String section, String rollNo, String bio) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.skillIds = skillIds;
        this.collegeName = collegeName;
        this.course = course;
        this.branch = branch;
        this.section = section;
        this.rollNo = rollNo;
        this.bio = bio;
    }
}