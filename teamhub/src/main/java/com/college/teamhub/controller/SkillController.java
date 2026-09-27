package com.college.teamhub.controller;

import com.college.teamhub.dto.SkillResponse;
import com.college.teamhub.entity.Skill;
import com.college.teamhub.service.SkillService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class SkillController {

    private final SkillService skillService;

    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    @PostMapping("/skills")
    public SkillResponse createSkill(@RequestBody Skill skill) {
        return skillService.createSkill(skill);
    }

    @GetMapping("/skills")
    public List<SkillResponse> getAllSkills() {
        return skillService.getAllSkills();
    }
}