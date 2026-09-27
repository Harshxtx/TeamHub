package com.college.teamhub.repository;

import com.college.teamhub.entity.User;
import com.college.teamhub.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    Optional<User> findFirstByRole(UserRole role);
}
