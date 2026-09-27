package com.college.teamhub.entity;

import jakarta.persistence.*;

@Entity
public class JoinRequest {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne
    private User user;

    @ManyToOne
    private Team team;

    @Enumerated(EnumType.STRING)
    private JoinRequestStatus status;

    public JoinRequest() {}

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }

    public void setUser(User user) { this.user = user; }

    public Team getTeam() { return team; }

    public void setTeam(Team team) { this.team = team; }

    public JoinRequestStatus getStatus() { return status; }

    public void setStatus(JoinRequestStatus status) { this.status = status; }
}