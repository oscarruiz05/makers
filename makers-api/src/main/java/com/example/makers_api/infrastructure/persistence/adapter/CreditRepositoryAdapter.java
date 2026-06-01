package com.example.makers_api.infrastructure.persistence.adapter;

import com.example.makers_api.domain.exception.ResourceNotFoundException;
import com.example.makers_api.domain.model.Credit;
import com.example.makers_api.domain.model.CreditStatus;
import com.example.makers_api.domain.port.CreditRepositoryPort;
import com.example.makers_api.infrastructure.persistence.entities.CreditEntity;
import com.example.makers_api.infrastructure.persistence.entities.UserEntity;
import com.example.makers_api.infrastructure.persistence.mappers.CreditMapper;
import com.example.makers_api.infrastructure.persistence.repositories.CreditJpaRepository;
import com.example.makers_api.infrastructure.persistence.repositories.UserJpaRepository;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Component
@AllArgsConstructor
public class CreditRepositoryAdapter implements CreditRepositoryPort {

    private final CreditJpaRepository creditJpaRepository;
    private final UserJpaRepository userJpaRepository;
    private final CreditMapper creditMapper;

    @Override
    @Caching(evict = {
            @CacheEvict(value = "creditsAll", allEntries = true),
            @CacheEvict(value = "creditsByUser", allEntries = true)
    })
    public Credit save(Long userId, BigDecimal amount, Integer termMonths) {
        UserEntity owner = userJpaRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + userId));

        Instant now = Instant.now();
        CreditEntity entity = new CreditEntity();
        entity.setUser(owner);
        entity.setAmount(amount);
        entity.setTerm(termMonths);
        entity.setStatus(CreditStatus.PENDING);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);

        return creditMapper.toDomain(creditJpaRepository.save(entity));
    }

    @Override
    @Cacheable(value = "credits", key = "#id")
    public Optional<Credit> findById(Long id) {
        return creditJpaRepository.findById(id).map(creditMapper::toDomain);
    }

    @Override
    @Cacheable(value = "creditsByUser", key = "#userId")
    public List<Credit> findByUserId(Long userId) {
        return creditMapper.toDomainList(creditJpaRepository.findByUser_IdOrderByCreatedAtDesc(userId));
    }

    @Override
    @Cacheable(value = "creditsAll")
    public List<Credit> findAll() {
        return creditMapper.toDomainList(creditJpaRepository.findAllByOrderByCreatedAtDesc());
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "credits", key = "#id"),
            @CacheEvict(value = "creditsAll", allEntries = true),
            @CacheEvict(value = "creditsByUser", allEntries = true)
    })
    public Credit updateStatus(Long id, CreditStatus status) {
        CreditEntity entity = creditJpaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Credit not found with id " + id));
        entity.setStatus(status);
        entity.setUpdatedAt(Instant.now());
        return creditMapper.toDomain(creditJpaRepository.save(entity));
    }
}
