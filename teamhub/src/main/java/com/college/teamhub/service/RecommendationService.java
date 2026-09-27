package com.college.teamhub.service;

import com.college.teamhub.dto.TeamRecommendationResponse;
import com.college.teamhub.entity.Team;
import com.college.teamhub.entity.TeamRequirement;
import com.college.teamhub.entity.User;
import com.college.teamhub.exception.ResourceNotFoundException;
import com.college.teamhub.repository.TeamRepository;
import com.college.teamhub.repository.TeamMemberRepository;
import com.college.teamhub.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class RecommendationService {
    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final TeamRequirementService teamRequirementService;
    private final RequirementMatcher requirementMatcher;
    private final TeamMemberRepository teamMemberRepository;

    public RecommendationService(UserRepository userRepository, TeamRepository teamRepository, TeamRequirementService teamRequirementService, RequirementMatcher requirementMatcher, TeamMemberRepository teamMemberRepository) {
        this.userRepository = userRepository;
        this.teamRepository = teamRepository;
        this.teamRequirementService = teamRequirementService;
        this.requirementMatcher = requirementMatcher;
        this.teamMemberRepository = teamMemberRepository;
    }

    public List<TeamRecommendationResponse> getRecommendedTeams(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Recommendations only make sense once the user has added skills.
        if (user.getSkills() == null || user.getSkills().isEmpty()) {
            return new ArrayList<>();
        }

        List<Team> teams = teamRepository.findAll();

        List<TeamRecommendationResponse> recommendations = new ArrayList<>();
        for (Team team : teams) {
            // Never recommend a team the user already belongs to.
            if (teamMemberRepository.findByTeamIdAndUserId(team.getId(), user.getId()) != null) {
                continue;
            }

            List<TeamRequirement> requirements = teamRequirementService.getRequirementsForMatching(team.getId());

            List<String> matchedRequirements = new ArrayList<>();
            for (TeamRequirement requirement : requirements) {
                if (requirementMatcher.matches(user, requirement.getRequirement())) {
                    matchedRequirements.add(requirement.getRequirement());
                }
            }

            TeamRecommendationResponse response = new TeamRecommendationResponse();
            response.setTeamId(team.getId());
            response.setTeamName(team.getName());
            response.setDescription(team.getDescription());
            response.setTeamSize(team.getTeamSize());
            response.setMemberCount(teamMemberRepository.findByTeamId(team.getId()).size());

            response.setRecommended(!matchedRequirements.isEmpty());
            response.setMatchedRequirements(matchedRequirements);
            List<String> allRequirements = new ArrayList<>();
            for (TeamRequirement requirement : requirements) {
                allRequirements.add(requirement.getRequirement());
            }
            response.setRequirements(allRequirements);

            recommendations.add(response);
        }
        recommendations.sort((a, b) -> Boolean.compare(b.isRecommended(), a.isRecommended()));

        return recommendations;
    }
}