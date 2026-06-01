package com.example.makers_api.infrastructure.config;

import com.example.makers_api.domain.model.Role;
import com.example.makers_api.domain.model.User;
import com.example.makers_api.domain.port.PasswordEncoderPort;
import com.example.makers_api.domain.port.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepositoryPort userRepository;
    private final PasswordEncoderPort passwordEncoder;

    @Override
    public void run(String... args) {
        seed("Administrator", "admin@makers.com", "Admin123", Role.ROLE_ADMIN);
        seed("Demo User", "user@makers.com", "User1234", Role.ROLE_USER);
    }

    private void seed(String name, String email, String rawPassword, Role role) {
        if (userRepository.existsByEmail(email)) {
            return;
        }
        userRepository.save(new User(null, name, email, passwordEncoder.encode(rawPassword), role));
        log.info("Seeded {} account: {}", role, email);
    }
}
