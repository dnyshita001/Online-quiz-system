package com.example.quizmaster.config;

import com.example.quizmaster.entity.User;
import com.example.quizmaster.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        try {
            // Create admin user if not exists
            if (userRepository.findByEmail("admin@quizmaster.com").isEmpty()) {
                User admin = new User();
                admin.setName("Admin User");
                admin.setEmail("admin@quizmaster.com");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setUserType("admin");
                userRepository.save(admin);
                System.out.println("✅ Admin user created: admin@quizmaster.com / admin123");
            } else {
                System.out.println("ℹ️ Admin user already exists");
            }
        } catch (Exception e) {
            System.err.println("⚠️ Error initializing admin user: " + e.getMessage());
        }
    }
}
