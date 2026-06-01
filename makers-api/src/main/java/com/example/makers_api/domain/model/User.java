package com.example.makers_api.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

public record User(
        Long id,
        String name,
        String email,
        @JsonIgnore String password,
        Role role
) {
}
