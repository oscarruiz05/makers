package com.example.makers_api.infrastructure.web.controller;

import com.example.makers_api.application.port.in.AuthUseCase;
import com.example.makers_api.domain.model.User;
import com.example.makers_api.infrastructure.web.dto.AuthResponse;
import com.example.makers_api.infrastructure.web.dto.LoginRequest;
import com.example.makers_api.infrastructure.web.dto.RegisterRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthUseCase authUseCase;

    @PostMapping("/register")
    public ResponseEntity<User> register(@Valid @RequestBody RegisterRequest request) {
        User created = authUseCase.register(request.name(), request.email(), request.password());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthUseCase.AuthResult result = authUseCase.login(request.email(), request.password());
        AuthResponse response = new AuthResponse(
                result.token(), "Bearer", result.expiresInMs(), result.user());
        return ResponseEntity.ok(response);
    }
}
