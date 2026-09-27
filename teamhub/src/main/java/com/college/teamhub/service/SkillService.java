package com.college.teamhub.service;

import com.college.teamhub.dto.SkillResponse;
import com.college.teamhub.entity.Skill;
import com.college.teamhub.entity.User;
import com.college.teamhub.repository.SkillRepository;
import com.college.teamhub.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SkillService {

    private final SkillRepository skillRepository;
    private final UserRepository userRepository;

    public SkillService(
            SkillRepository skillRepository,
            UserRepository userRepository
    ) {
        this.skillRepository = skillRepository;
        this.userRepository = userRepository;
    }

    public SkillResponse createSkill(Skill skill) {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (skillRepository.findByNameIgnoreCase(skill.getName()).isPresent()) {
            throw new RuntimeException("Skill already exists");
        }

        skill.setCreatedBy(user);

        Skill savedSkill = skillRepository.save(skill);

        return new SkillResponse(
                savedSkill.getId(),
                savedSkill.getName()
        );
    }

    public List<SkillResponse> getAllSkills() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Skill> globalSkills =
                skillRepository.findByCreatedByIsNull();

        List<Skill> mySkills =
                skillRepository.findByCreatedById(user.getId());

        List<SkillResponse> responses = new ArrayList<>();

        for (Skill skill : globalSkills) {
            responses.add(new SkillResponse(
                    skill.getId(),
                    skill.getName()
            ));
        }

        for (Skill skill : mySkills) {
            responses.add(new SkillResponse(
                    skill.getId(),
                    skill.getName()
            ));
        }

        return responses;
    }
}