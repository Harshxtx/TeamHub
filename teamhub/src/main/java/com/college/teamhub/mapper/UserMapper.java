package com.college.teamhub.mapper;

import com.college.teamhub.dto.SkillResponse;
import com.college.teamhub.dto.UserResponse;
import com.college.teamhub.entity.Skill;
import com.college.teamhub.entity.User;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setCollegeName(user.getCollegeName());
        response.setCourse(user.getCourse());
        response.setBranch(user.getBranch());
        response.setSection(user.getSection());
        response.setRollNo(user.getRollNo());
        response.setBio(user.getBio());
        response.setRole(user.getRole());

        List<SkillResponse> skillResponses = new ArrayList<>();
        for (Skill skill : user.getSkills()) {
            SkillResponse skillResponse = new SkillResponse();
            skillResponse.setId(skill.getId());
            skillResponse.setName(skill.getName());
            skillResponses.add(skillResponse);
        }
        response.setSkills(skillResponses);

        return response;
    }
}