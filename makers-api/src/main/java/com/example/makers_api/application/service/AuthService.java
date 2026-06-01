package com.example.makers_api.application.service;

import com.example.makers_api.application.port.in.AuthUseCase;
import com.example.makers_api.domain.exception.EmailAlreadyExistsException;
import com.example.makers_api.domain.exception.InvalidCredentialsException;
import com.example.makers_api.domain.model.Role;
import com.example.makers_api.domain.model.User;
import com.example.makers_api.domain.port.PasswordEncoderPort;
import com.example.makers_api.domain.port.TokenProviderPort;
import com.example.makers_api.domain.port.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService implements AuthUseCase {

    private final UserRepositoryPort userRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final TokenProviderPort tokenProvider;

    @Override
    @Transactional
    public User register(String name, String email, String rawPassword) {
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException("Email already registered: " + email);
        }
        User toCreate = new User(
                null,
                name,
                email,
                passwordEncoder.encode(rawPassword),
                Role.ROLE_USER
        );
        return userRepository.save(toCreate);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResult login(String email, String rawPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(rawPassword, user.password())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        String token = tokenProvider.generateToken(user);
        return new AuthResult(token, tokenProvider.getExpirationMs(), user);
    }
}
