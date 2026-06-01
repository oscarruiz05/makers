package com.example.makers_api.domain.model;

public record User(
        Long id,
        String email,
        String password,
        Role role
) {
}
