package com.college.teamhub.service;

import com.college.teamhub.dto.UpdateUserRequest;
import com.college.teamhub.dto.UserRequest;
import com.college.teamhub.dto.UserResponse;
import com.college.teamhub.entity.Skill;
import com.college.teamhub.entity.UserRole;
import com.college.teamhub.mapper.UserMapper;
import com.college.teamhub.repository.SkillRepository;
import com.college.teamhub.repository.UserRepository;
import org.springframework.stereotype.Service;
import com.college.teamhub.entity.User;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository, SkillRepository skillRepository, PasswordEncoder passwordEncoder, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
    }

    public UserResponse createUser(UserRequest userRequest) {
        User user = new User();
        user.setRole(UserRole.STUDENT);
        user.setName(userRequest.getName());
        user.setEmail(userRequest.getEmail());
        user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        user.setCollegeName(userRequest.getCollegeName());
        user.setCourse(userRequest.getCourse());
        user.setBranch(userRequest.getBranch());
        user.setSection(userRequest.getSection());
        user.setRollNo(userRequest.getRollNo());
        user.setBio(userRequest.getBio());
        if (userRequest.getSkillIds() != null) {
            List<Skill> skills =
                    skillRepository.findAllById(userRequest.getSkillIds());

            user.setSkills(skills);
        }

        User savedUser = userRepository.save(user);

        return userMapper.toResponse(savedUser);
    }

    public UserResponse updateUser(Long id, UpdateUserRequest userRequest) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setName(userRequest.getName());
        user.setCollegeName(userRequest.getCollegeName());
        user.setCourse(userRequest.getCourse());
        user.setBranch(userRequest.getBranch());
        user.setSection(userRequest.getSection());
        user.setRollNo(userRequest.getRollNo());
        user.setBio(userRequest.getBio());

        if (userRequest.getSkillIds() != null) {
            List<Skill> skills = skillRepository.findAllById(userRequest.getSkillIds());
            user.setSkills(skills);
        }

        User updatedUser = userRepository.save(user);

        return userMapper.toResponse(updatedUser);
    }

    public List<UserResponse> getAllUsers() {
        List<User> users = userRepository.findAll();
        List<UserResponse> userResponses = new ArrayList<>();
        for (User user : users) {
            userResponses.add(userMapper.toResponse(user));
        }
        return userResponses;
    }

    public UserResponse getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return userMapper.toResponse(user);
    }
}
