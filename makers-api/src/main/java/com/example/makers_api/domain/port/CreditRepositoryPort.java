package com.example.makers_api.domain.port;

import com.example.makers_api.domain.model.Credit;
import com.example.makers_api.domain.model.CreditStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface CreditRepositoryPort {
    Credit save(Long userId, BigDecimal amount, Integer termMonths);
    Optional<Credit> findById(Long id);
    List<Credit> findByUserId(Long userId);
    List<Credit> findAll();
    Credit updateStatus(Long id, CreditStatus status);
}
