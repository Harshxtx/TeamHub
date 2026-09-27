package com.college.teamhub.repository;

import com.college.teamhub.entity.JoinRequest;
import com.college.teamhub.entity.JoinRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JoinRequestRepository extends JpaRepository<JoinRequest, Long> {
    boolean existsByUserIdAndTeamIdAndStatus(Long userId, Long teamId, JoinRequestStatus status);

    List<JoinRequest> findByTeamIdAndStatus(Long teamId, JoinRequestStatus status);

    List<JoinRequest> findByUserIdOrderByIdDesc(Long userId);

    void deleteByTeamId(Long teamId);
}