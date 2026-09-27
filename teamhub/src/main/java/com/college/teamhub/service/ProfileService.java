package com.college.teamhub.service;

import com.college.teamhub.dto.ProfileUpdateRequest;
import com.college.teamhub.entity.User;
import com.college.teamhub.repository.SkillRepository;
import com.college.teamhub.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class ProfileService {

    private final AuthenticatedUserService authenticatedUserService;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;

    public ProfileService(AuthenticatedUserService authenticatedUserService, UserRepository userRepository,  SkillRepository skillRepository) {
        this.authenticatedUserService = authenticatedUserService;
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
    }

    public User updateProfile(ProfileUpdateRequest request) {

        User user = authenticatedUserService.getCurrentUser();

        if (request.getName() != null) {
            user.setName(request.getName());
        }

        if (request.getCollegeName() != null) {
            user.setCollegeName(request.getCollegeName());
        }

        if (request.getCourse() != null) {
            user.setCourse(request.getCourse());
        }

        if (request.getBranch() != null) {
            user.setBranch(request.getBranch());
        }

        if (request.getSection() != null) {
            user.setSection(request.getSection());
        }

        if (request.getRollNo() != null) {
            user.setRollNo(request.getRollNo());
        }

        if (request.getBio() != null) {
            user.setBio(request.getBio());
        }

        if (request.getSkillIds() != null) {
            user.setSkills(skillRepository.findAllById(request.getSkillIds()));
        }

        return userRepository.save(user);
    }

    public User getProfile() {
        return authenticatedUserService.getCurrentUser();
    }
}