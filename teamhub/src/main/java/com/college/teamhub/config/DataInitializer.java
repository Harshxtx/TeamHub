package com.college.teamhub.config;

import com.college.teamhub.entity.Skill;
import com.college.teamhub.entity.User;
import com.college.teamhub.entity.UserRole;
import com.college.teamhub.repository.SkillRepository;
import com.college.teamhub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initializeData(
            SkillRepository skillRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${ADMIN_EMAIL}") String adminEmail,
            @Value("${ADMIN_PASSWORD}") String adminPassword) {

        return args -> {

            String[] skills = {
                    "Java",
                    "Spring Boot",
                    "Python",
                    "JavaScript",
                    "React",
                    "HTML/CSS",
                    "MongoDB",
                    "MySQL",
                    "PostgreSQL",
                    "Docker",
                    "Git",
                    "AWS",
                    "Deployment",
                    "AI/ML",
                    "Testing"
            };

            for (String skillName : skills) {
                if (skillRepository.findByNameIgnoreCase(skillName).isEmpty()) {
                    Skill skill = new Skill();
                    skill.setName(skillName);
                    skillRepository.save(skill);
                }
            }

            // Existing users created before roles were introduced are students.
            for (User user : userRepository.findAll()) {
                if (user.getRole() == null) {
                    user.setRole(UserRole.STUDENT);
                    userRepository.save(user);
                }
            }

            // Create or update the single configured admin account.
            User admin = userRepository.findFirstByRole(UserRole.ADMIN).orElse(null);
            User configuredUser = userRepository.findByEmail(adminEmail).orElse(null);

            if (admin == null) {
                admin = configuredUser;
                if (admin == null) {
                    admin = new User();
                    admin.setName("Admin");
                }
            } else if (configuredUser != null && !configuredUser.getId().equals(admin.getId())) {
                throw new IllegalStateException(
                        "ADMIN_EMAIL belongs to another user. Choose an unused admin email or remove that user first."
                );
            }

            admin.setName("Admin");
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRole(UserRole.ADMIN);
            userRepository.save(admin);
        };
    }
}
