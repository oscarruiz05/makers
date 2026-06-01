package com.example.makers_api.infrastructure.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreditRequest(
        @NotNull(message = "Amount is required")
        @DecimalMin(value = "1.0", message = "Amount must be greater than zero")
        @Digits(integer = 17, fraction = 2, message = "Amount must have at most 2 decimals")
        BigDecimal amount,

        @NotNull(message = "Term (months) is required")
        @Min(value = 1, message = "Term must be at least 1 month")
        @Max(value = 360, message = "Term cannot exceed 360 months")
        Integer term
) {
}
