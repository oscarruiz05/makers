package com.example.makers_api.infrastructure.persistence.repositories;

import com.example.makers_api.infrastructure.persistence.entities.CreditEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CreditJpaRepository extends JpaRepository<CreditEntity, Long> {
}
