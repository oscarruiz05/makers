package com.example.makers_api.domain.model;

import java.math.BigDecimal;
import java.time.Instant;

public record Credit(
        Long id,
        Long userId,
        String userEmail,
        BigDecimal amount,
        Integer term,
        CreditStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
