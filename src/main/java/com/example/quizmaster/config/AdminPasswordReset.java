package com.example.quizmaster.config;

import com.example.quizmaster.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Order(2) // Run after DataInitializer
public class AdminPasswordReset implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminPasswordReset(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        try {
            // Update admin password to ensure it's correctly encoded
            userRepository.findByEmail("admin@quizmaster.com").ifPresent(admin -> {
                String newPassword = passwordEncoder.encode("admin123");
                admin.setPassword(newPassword);
                userRepository.save(admin);
                System.out.println("✅ Admin password has been reset/updated successfully");
            });
        } catch (Exception e) {
            System.err.println("⚠️ Error resetting admin password: " + e.getMessage());
        }
    }
}
