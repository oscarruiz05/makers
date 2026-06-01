package com.example.makers_api.infrastructure.persistence.adapter;

import com.example.makers_api.domain.model.User;
import com.example.makers_api.domain.port.UserRepositoryPort;
import com.example.makers_api.infrastructure.persistence.entities.UserEntity;
import com.example.makers_api.infrastructure.persistence.mappers.UserMapper;
import com.example.makers_api.infrastructure.persistence.repositories.UserJpaRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@AllArgsConstructor
public class UserRepositoryAdapter implements UserRepositoryPort {

    private final UserJpaRepository userJpaRepository;
    private final UserMapper userMapper;

    @Override
    public Optional<User> findByEmail(String email) {
        UserEntity user = userJpaRepository.findByEmail(email).orElse(null);
        return Optional.ofNullable(this.userMapper.toDomain(user));
    }

    @Override
    public List<User> findAll() {
        return this.userMapper.toDomainList(this.userJpaRepository.findAll());
    }

    @Override
    public Optional<User> findById(Long id) {
        UserEntity user = userJpaRepository.findById(id).orElse(null);
        return Optional.ofNullable(this.userMapper.toDomain(user));
    }

    @Override
    public User save(User user) {
        UserEntity userEntity = this.userMapper.toEntity(user);
        return this.userMapper.toDomain(this.userJpaRepository.save(userEntity));
    }

    @Override
    public boolean existsByEmail(String email) {
        return this.userJpaRepository.existsByEmail(email);
    }
}
