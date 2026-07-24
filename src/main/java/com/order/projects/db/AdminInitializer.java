package com.order.projects.db;

import com.order.projects.entity.User;
import com.order.projects.enums.ActiveStatus;
import com.order.projects.enums.Role;
import com.order.projects.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${ADMIN_USERNAME}")
    private String username;

    @Value("${ADMIN_EMAIL}")
    private String email;

    @Value("${ADMIN_PASSWORD}")
    private String password;

    @Override
    public void run(String... args) {

        if (!userRepository.existsByUserName(username)) {

            User admin = new User();

            admin.setUserName(username);
            admin.setEmail(email);
            admin.setPassword(passwordEncoder.encode(password));
            admin.setRole(Role.ROLE_ADMIN);
            admin.setActive(ActiveStatus.ACTIVE);

            userRepository.save(admin);
        }
    }
}
