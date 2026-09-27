package com.college.teamhub.service;

import com.college.teamhub.entity.Skill;
import com.college.teamhub.entity.User;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;

@Service
public class RequirementMatcher {
    private final Map<String, Set<String>> requirementSkills = Map.of(
            "backend",
            Set.of("java", "python", "node.js", "node", "spring boot", "express.js", "django", "flask", "c#", ".net", "php"),

            "backend developer",
            Set.of("java", "python", "node.js", "node", "spring boot", "express.js", "django", "flask", "c#", ".net", "php"),

            "frontend",
            Set.of("html/css", "html", "css", "javascript", "typescript", "react", "angular", "vue.js", "vue", "next.js", "next"),

            "frontend developer",
            Set.of("html/css", "html", "css", "javascript", "typescript", "react", "angular", "vue.js", "vue", "next.js", "next"),

            "ai/ml",
            Set.of("python", "machine learning", "tensorflow", "pytorch", "scikit-learn", "deep learning", "nlp", "computer vision"),

            "devops",
            Set.of("docker", "kubernetes", "aws", "azure", "gcp", "ci/cd", "deployment"),

            "deployment",
            Set.of("docker", "aws", "azure", "gcp", "ci/cd", "kubernetes", "deployment"),

            "database",
            Set.of("mysql", "postgresql", "mongodb", "sql"),

            "database developer",
            Set.of("mysql", "postgresql", "mongodb", "sql"),

            "ui/ux",
            Set.of("figma", "ui/ux design")
    );

    public boolean matches(User user, String requirement) {
        if (user.getSkills() == null || user.getSkills().isEmpty() || requirement == null) {
            return false;
        }

        String normalizedRequirement = requirement.toLowerCase().trim();

        for (Map.Entry<String, Set<String>> entry : requirementSkills.entrySet()) {
            if (normalizedRequirement.equals(entry.getKey())
                    || normalizedRequirement.contains(entry.getKey())) {
                for (Skill skill : user.getSkills()) {
                    if (entry.getValue().contains(skill.getName().toLowerCase().trim())) {
                        return true;
                    }
                }
            }
        }

        // Also support direct matching for custom or predefined skills.
        for (Skill skill : user.getSkills()) {
            String skillName = skill.getName().toLowerCase().trim();
            if (normalizedRequirement.equals(skillName)
                    || normalizedRequirement.contains(skillName)) {
                return true;
            }
        }

        return false;
    }
}
