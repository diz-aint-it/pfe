package com.horizonenergy.backend.config;

import com.horizonenergy.backend.model.User;
import com.horizonenergy.backend.model.Role;
import com.horizonenergy.backend.model.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class DataInitializationConfig {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostConstruct
    public void initializeData() {
        // Check if admin user already exists
        if (userRepository.findByEmail("admin@horizopenergy.com").isEmpty()) {
            User adminUser = new User();
            adminUser.setFirstName("Admin");
            adminUser.setLastName("User");
            adminUser.setEmail("admin@horizopenergy.com");
            adminUser.setPassword(passwordEncoder.encode("admin123"));
            adminUser.setCompanyName("Horizop Energy");
            adminUser.setRole(Role.ADMIN);
            adminUser.setEmailVerified(true);
            
            userRepository.save(adminUser);
            System.out.println("Admin user created successfully!");
            System.out.println("Email: admin@horizopenergy.com");
            System.out.println("Password: admin123");
        }
    }
} 