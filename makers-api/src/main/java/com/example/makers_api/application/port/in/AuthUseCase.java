package com.example.makers_api.application.port.in;

import com.example.makers_api.domain.model.User;

public interface AuthUseCase {

    User register(String name, String email, String rawPassword);

    AuthResult login(String email, String rawPassword);

    record AuthResult(String token, long expiresInMs, User user) {}
}
