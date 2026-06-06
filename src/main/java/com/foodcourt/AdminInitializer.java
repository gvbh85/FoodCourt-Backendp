package com.foodcourt;

import com.foodcourt.entity.Role;
import com.foodcourt.entity.User;
import com.foodcourt.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner initAdmin(UserRepository userRepository) {
        return args -> {

            if (userRepository.findByUsername("admin").isEmpty()) {

                User admin = new User();
                admin.setUsername("admin");
                admin.setEmail("admin@gmail.com");

                // ✅ THIS PASSWORD YOU WILL USE
                admin.setPassword(passwordEncoder.encode("admin"));

                admin.setRole(Role.ADMIN);

                userRepository.save(admin);

                System.out.println("✅ Admin created successfully!");

            } else {
                System.out.println("⚡ Admin already exists!");
            }
        };
    }
}