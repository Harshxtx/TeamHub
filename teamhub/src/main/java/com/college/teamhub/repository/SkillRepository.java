package com.college.teamhub.repository;

import com.college.teamhub.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SkillRepository extends JpaRepository<Skill, Long> {
    Optional<Skill> findByNameIgnoreCase(String name);
    List<Skill> findByCreatedById(Long userId);
    List<Skill> findByCreatedByIsNull();
}