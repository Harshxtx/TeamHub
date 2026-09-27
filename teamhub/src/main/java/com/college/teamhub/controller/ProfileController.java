package com.college.teamhub.controller;

import com.college.teamhub.dto.ProfileUpdateRequest;
import com.college.teamhub.dto.UserResponse;
import com.college.teamhub.entity.User;
import com.college.teamhub.mapper.UserMapper;
import com.college.teamhub.service.ProfileService;
import org.springframework.web.bind.annotation.*;

@RestController
public class ProfileController {

    private final ProfileService profileService;
    private final UserMapper userMapper;

    public ProfileController(ProfileService profileService, UserMapper userMapper) {
        this.profileService = profileService;
        this.userMapper = userMapper;
    }

    @PutMapping("/profile")
    public UserResponse updateProfile(@RequestBody ProfileUpdateRequest request) {
        User user = profileService.updateProfile(request);

        return userMapper.toResponse(user);
    }

    @GetMapping("/profile")
    public UserResponse getProfile() {
        User user = profileService.getProfile();

        return userMapper.toResponse(user);
    }
}