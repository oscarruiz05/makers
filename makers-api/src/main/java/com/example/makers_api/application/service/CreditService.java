package com.example.makers_api.application.service;

import com.example.makers_api.application.port.in.ManageCreditUseCase;
import com.example.makers_api.domain.exception.AccessDeniedDomainException;
import com.example.makers_api.domain.exception.BusinessRuleException;
import com.example.makers_api.domain.exception.ResourceNotFoundException;
import com.example.makers_api.domain.model.Credit;
import com.example.makers_api.domain.model.CreditStatus;
import com.example.makers_api.domain.model.User;
import com.example.makers_api.domain.port.CreditRepositoryPort;
import com.example.makers_api.domain.port.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CreditService implements ManageCreditUseCase {

    private final CreditRepositoryPort creditRepository;
    private final UserRepositoryPort userRepository;

    @Override
    @Transactional
    public Credit requestCredit(String applicantEmail, BigDecimal amount, Integer termMonths) {
        if (amount == null || amount.signum() <= 0) {
            throw new BusinessRuleException("Loan amount must be greater than zero");
        }
        if (termMonths == null || termMonths <= 0) {
            throw new BusinessRuleException("Loan term (months) must be greater than zero");
        }

        User applicant = userRepository.findByEmail(applicantEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email " + applicantEmail));

        return creditRepository.save(applicant.id(), amount, termMonths);
    }

    @Override
    @Transactional(readOnly = true)
    public Credit getCredit(Long creditId, String requesterEmail, boolean isAdmin) {
        Credit credit = creditRepository.findById(creditId)
                .orElseThrow(() -> new ResourceNotFoundException("Credit not found with id " + creditId));

        if (!isAdmin && !credit.userEmail().equalsIgnoreCase(requesterEmail)) {
            throw new AccessDeniedDomainException("You are not allowed to access this loan");
        }
        return credit;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Credit> getCreditsForUser(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email " + userEmail));
        return creditRepository.findByUserId(user.id());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Credit> getAllCredits() {
        return creditRepository.findAll();
    }

    @Override
    @Transactional
    public Credit approve(Long creditId) {
        return changeStatus(creditId, CreditStatus.APPROVED);
    }

    @Override
    @Transactional
    public Credit reject(Long creditId) {
        return changeStatus(creditId, CreditStatus.REJECTED);
    }

    private Credit changeStatus(Long creditId, CreditStatus newStatus) {
        Credit credit = creditRepository.findById(creditId)
                .orElseThrow(() -> new ResourceNotFoundException("Credit not found with id " + creditId));

        if (credit.status() != CreditStatus.PENDING) {
            throw new BusinessRuleException(
                    "Only pending loans can be decided; current status is " + credit.status());
        }
        return creditRepository.updateStatus(creditId, newStatus);
    }
}
