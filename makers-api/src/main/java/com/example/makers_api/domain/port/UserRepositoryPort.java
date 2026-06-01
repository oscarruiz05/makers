package com.example.makers_api.domain.port;

import com.example.makers_api.domain.model.Role;
import com.example.makers_api.domain.model.User;

import java.util.Optional;

public interface UserRepositoryPort {
    Optional<User> findByEmail(String email);
    Optional<User> findById(Long id);
    User save(User user);
    boolean existsByEmail(String email);
}
