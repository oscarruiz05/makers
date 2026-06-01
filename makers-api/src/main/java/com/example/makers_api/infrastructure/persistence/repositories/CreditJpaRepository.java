package com.example.makers_api.infrastructure.persistence.repositories;

import com.example.makers_api.infrastructure.persistence.entities.CreditEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CreditJpaRepository extends JpaRepository<CreditEntity, Long> {
    List<CreditEntity> findByUser_IdOrderByCreatedAtDesc(Long userId);

    List<CreditEntity> findAllByOrderByCreatedAtDesc();
}
