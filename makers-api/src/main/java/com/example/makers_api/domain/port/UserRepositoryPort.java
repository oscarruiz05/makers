package com.example.makers_api.domain.port;

import com.example.makers_api.domain.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepositoryPort {
    Optional<User> findByEmail(String email);
    Optional<User> findById(Long id);
    List<User> findAll();
    User save(User user);
    boolean existsByEmail(String email);
}
