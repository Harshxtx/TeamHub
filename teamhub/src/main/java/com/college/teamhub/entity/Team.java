package com.college.teamhub.entity;

import jakarta.persistence.*;

@Entity
public class Team {

    @Id
    @GeneratedValue
    private Long id;

    private String name;
    private String description;
    private Integer teamSize;

    @ManyToOne
    private User leader;

    public Team() {}

    public Team(Long id, String name, String description, Integer teamSize, User leader) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.teamSize = teamSize;
        this.leader = leader;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public Integer getTeamSize() {
        return teamSize;
    }
    public void setTeamSize(Integer teamSize) {
        this.teamSize = teamSize;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public User getLeader() {
        return leader;
    }

    public void setLeader(User leader) {
        this.leader = leader;
    }
}