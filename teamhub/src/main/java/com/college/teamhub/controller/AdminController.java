package com.college.teamhub.controller;

import com.college.teamhub.dto.TeamResponse;
import com.college.teamhub.dto.UserResponse;
import com.college.teamhub.dto.admin.AdminTeamUpdateRequest;
import com.college.teamhub.dto.admin.AdminUserUpdateRequest;
import com.college.teamhub.entity.User;
import com.college.teamhub.repository.UserRepository;
import com.college.teamhub.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {
    private final AdminService adminService;
    private final UserRepository userRepository;

    public AdminController(AdminService adminService, UserRepository userRepository) {
        this.adminService = adminService;
        this.userRepository = userRepository;
    }

    @GetMapping("/users")
    public List<UserResponse> getUsers() { return adminService.getUsers(); }

    @PutMapping("/users/{id}")
    public UserResponse updateUser(@PathVariable Long id, @RequestBody AdminUserUpdateRequest request) {
        return adminService.updateUser(id, request);
    }

    @DeleteMapping("/users/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        User admin = userRepository.findByEmail(
                org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName()
        ).orElseThrow();
        adminService.deleteUser(id, admin.getId());
    }

    @GetMapping("/teams")
    public List<TeamResponse> getTeams() { return adminService.getTeams(); }

    @PutMapping("/teams/{id}")
    public TeamResponse updateTeam(@PathVariable Long id, @Valid @RequestBody AdminTeamUpdateRequest request) {
        return adminService.updateTeam(id, request);
    }

    @DeleteMapping("/teams/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTeam(@PathVariable Long id) { adminService.deleteTeam(id); }
}
