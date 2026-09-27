package com.college.teamhub.service;

import com.college.teamhub.dto.TeamResponse;
import com.college.teamhub.dto.UserResponse;
import com.college.teamhub.dto.admin.AdminTeamUpdateRequest;
import com.college.teamhub.dto.admin.AdminUserUpdateRequest;
import com.college.teamhub.entity.*;
import com.college.teamhub.exception.BadRequestException;
import com.college.teamhub.exception.ResourceNotFoundException;
import com.college.teamhub.mapper.UserMapper;
import com.college.teamhub.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class AdminService {
    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final TeamRequirementRepository teamRequirementRepository;
    private final JoinRequestRepository joinRequestRepository;
    private final SkillRepository skillRepository;
    private final UserMapper userMapper;

    public AdminService(UserRepository userRepository,
                        TeamRepository teamRepository,
                        TeamMemberRepository teamMemberRepository,
                        TeamRequirementRepository teamRequirementRepository,
                        JoinRequestRepository joinRequestRepository,
                        SkillRepository skillRepository,
                        UserMapper userMapper) {
        this.userRepository = userRepository;
        this.teamRepository = teamRepository;
        this.teamMemberRepository = teamMemberRepository;
        this.teamRequirementRepository = teamRequirementRepository;
        this.joinRequestRepository = joinRequestRepository;
        this.skillRepository = skillRepository;
        this.userMapper = userMapper;
    }

    public List<UserResponse> getUsers() {
        return userRepository.findAll().stream().map(userMapper::toResponse).toList();
    }

    public List<TeamResponse> getTeams() {
        List<TeamResponse> responses = new ArrayList<>();
        for (Team team : teamRepository.findAll()) {
            TeamResponse response = new TeamResponse();
            response.setId(team.getId());
            response.setName(team.getName());
            response.setDescription(team.getDescription());
            response.setTeamSize(team.getTeamSize());
            response.setLeaderId(team.getLeader().getId());
            response.setLeaderName(team.getLeader().getName());
            response.setMemberCount(teamMemberRepository.findByTeamId(team.getId()).size());
            List<String> requirements = new ArrayList<>();
            for (TeamRequirement requirement : teamRequirementRepository.findByTeamId(team.getId())) {
                requirements.add(requirement.getRequirement());
            }
            response.setRequirements(requirements);
            responses.add(response);
        }
        return responses;
    }

    public UserResponse updateUser(Long id, AdminUserUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setCollegeName(request.getCollegeName());
        user.setCourse(request.getCourse());
        user.setBranch(request.getBranch());
        user.setSection(request.getSection());
        user.setRollNo(request.getRollNo());
        user.setBio(request.getBio());
        if (request.getSkillIds() != null) {
            user.setSkills(skillRepository.findAllById(request.getSkillIds()));
        }
        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }

        return userMapper.toResponse(userRepository.save(user));
    }

    public TeamResponse updateTeam(Long teamId, AdminTeamUpdateRequest request) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found"));

        int memberCount = teamMemberRepository.findByTeamId(teamId).size();
        if (request.getTeamSize() < memberCount) {
            throw new BadRequestException("Team size cannot be smaller than the current member count");
        }

        team.setName(request.getName());
        team.setDescription(request.getDescription());
        team.setTeamSize(request.getTeamSize());
        teamRepository.save(team);

        return getTeams().stream()
                .filter(t -> t.getId().equals(teamId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Team not found"));
    }

    @Transactional
    public void deleteTeam(Long teamId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found"));
        joinRequestRepository.deleteByTeamId(teamId);
        teamRequirementRepository.deleteByTeamId(teamId);
        teamMemberRepository.deleteByTeamId(teamId);
        teamRepository.delete(team);
    }

    @Transactional
    public void deleteUser(Long userId, Long adminId) {
        if (userId.equals(adminId)) {
            throw new BadRequestException("The admin account cannot delete itself");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getRole() == UserRole.ADMIN) {
            throw new BadRequestException("Another admin account cannot be deleted from this dashboard");
        }

        List<Team> ownedTeams = teamRepository.findAll().stream()
                .filter(team -> team.getLeader().getId().equals(userId))
                .toList();
        for (Team team : ownedTeams) {
            deleteTeam(team.getId());
        }

        List<JoinRequest> requests = joinRequestRepository.findAll().stream()
                .filter(request -> request.getUser().getId().equals(userId))
                .toList();
        joinRequestRepository.deleteAll(requests);

        List<TeamMember> memberships = teamMemberRepository.findAll().stream()
                .filter(member -> member.getUser().getId().equals(userId))
                .toList();
        teamMemberRepository.deleteAll(memberships);

        List<Skill> customSkills = skillRepository.findByCreatedById(userId);
        for (Skill skill : customSkills) {
            skill.setCreatedBy(null);
        }
        skillRepository.saveAll(customSkills);

        user.setSkills(new ArrayList<>());
        userRepository.save(user);
        userRepository.delete(user);
    }
}
