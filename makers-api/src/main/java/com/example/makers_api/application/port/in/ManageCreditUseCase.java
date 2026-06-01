package com.example.makers_api.application.port.in;

import com.example.makers_api.domain.model.Credit;

import java.math.BigDecimal;
import java.util.List;

public interface ManageCreditUseCase {

    Credit requestCredit(String applicantEmail, BigDecimal amount, Integer termMonths);

    Credit getCredit(Long creditId, String requesterEmail, boolean isAdmin);

    List<Credit> getCreditsForUser(String userEmail);

    List<Credit> getAllCredits();

    Credit approve(Long creditId);

    Credit reject(Long creditId);
}
