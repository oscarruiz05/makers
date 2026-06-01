package com.example.makers_api.infrastructure.web.dto;

import com.example.makers_api.domain.model.User;

public record AuthResponse(
        String token,
        String tokenType,
        long expiresInMs,
        User user
) {
}
