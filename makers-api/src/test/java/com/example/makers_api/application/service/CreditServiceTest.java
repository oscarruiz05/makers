package com.example.makers_api.application.service;

import com.example.makers_api.domain.exception.AccessDeniedDomainException;
import com.example.makers_api.domain.exception.BusinessRuleException;
import com.example.makers_api.domain.exception.ResourceNotFoundException;
import com.example.makers_api.domain.model.Credit;
import com.example.makers_api.domain.model.CreditStatus;
import com.example.makers_api.domain.model.Role;
import com.example.makers_api.domain.model.User;
import com.example.makers_api.domain.port.CreditRepositoryPort;
import com.example.makers_api.domain.port.UserRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreditServiceTest {

    @Mock
    private CreditRepositoryPort creditRepository;

    @Mock
    private UserRepositoryPort userRepository;

    @InjectMocks
    private CreditService creditService;

    private static final String USER_EMAIL = "user@makers.com";

    private User user() {
        return new User(1L, "Demo", USER_EMAIL, "hashed", Role.ROLE_USER);
    }

    private Credit credit(Long id, CreditStatus status) {
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        return new Credit(id, 1L, USER_EMAIL, new BigDecimal("1000.00"), 12, status, now, now);
    }

    @Test
    void requestCredit_persistsPendingLoan() {
        when(userRepository.findByEmail(USER_EMAIL)).thenReturn(Optional.of(user()));
        when(creditRepository.save(eq(1L), any(), eq(12))).thenReturn(credit(10L, CreditStatus.PENDING));

        Credit result = creditService.requestCredit(USER_EMAIL, new BigDecimal("1000.00"), 12);

        assertThat(result.status()).isEqualTo(CreditStatus.PENDING);
        verify(creditRepository).save(1L, new BigDecimal("1000.00"), 12);
    }

    @Test
    void requestCredit_rejectsNonPositiveAmount() {
        assertThatThrownBy(() -> creditService.requestCredit(USER_EMAIL, BigDecimal.ZERO, 12))
                .isInstanceOf(BusinessRuleException.class);
        verify(creditRepository, never()).save(any(), any(), any());
    }

    @Test
    void requestCredit_failsWhenUserMissing() {
        when(userRepository.findByEmail(USER_EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> creditService.requestCredit(USER_EMAIL, new BigDecimal("500.00"), 6))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void approve_movesPendingToApproved() {
        when(creditRepository.findById(10L)).thenReturn(Optional.of(credit(10L, CreditStatus.PENDING)));
        when(creditRepository.updateStatus(10L, CreditStatus.APPROVED))
                .thenReturn(credit(10L, CreditStatus.APPROVED));

        Credit result = creditService.approve(10L);

        assertThat(result.status()).isEqualTo(CreditStatus.APPROVED);
        ArgumentCaptor<CreditStatus> statusCaptor = ArgumentCaptor.forClass(CreditStatus.class);
        verify(creditRepository).updateStatus(eq(10L), statusCaptor.capture());
        assertThat(statusCaptor.getValue()).isEqualTo(CreditStatus.APPROVED);
    }

    @Test
    void approve_failsWhenNotPending() {
        when(creditRepository.findById(10L)).thenReturn(Optional.of(credit(10L, CreditStatus.APPROVED)));

        assertThatThrownBy(() -> creditService.approve(10L))
                .isInstanceOf(BusinessRuleException.class);
        verify(creditRepository, never()).updateStatus(any(), any());
    }

    @Test
    void reject_movesPendingToRejected() {
        when(creditRepository.findById(10L)).thenReturn(Optional.of(credit(10L, CreditStatus.PENDING)));
        when(creditRepository.updateStatus(10L, CreditStatus.REJECTED))
                .thenReturn(credit(10L, CreditStatus.REJECTED));

        Credit result = creditService.reject(10L);

        assertThat(result.status()).isEqualTo(CreditStatus.REJECTED);
    }

    @Test
    void approve_failsWhenCreditMissing() {
        when(creditRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> creditService.approve(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getCredit_allowsOwner() {
        when(creditRepository.findById(10L)).thenReturn(Optional.of(credit(10L, CreditStatus.PENDING)));

        Credit result = creditService.getCredit(10L, USER_EMAIL, false);

        assertThat(result.id()).isEqualTo(10L);
    }

    @Test
    void getCredit_deniesOtherNonAdminUser() {
        when(creditRepository.findById(10L)).thenReturn(Optional.of(credit(10L, CreditStatus.PENDING)));

        assertThatThrownBy(() -> creditService.getCredit(10L, "intruder@makers.com", false))
                .isInstanceOf(AccessDeniedDomainException.class);
    }

    @Test
    void getCredit_allowsAdminForAnyLoan() {
        when(creditRepository.findById(10L)).thenReturn(Optional.of(credit(10L, CreditStatus.PENDING)));

        Credit result = creditService.getCredit(10L, "admin@makers.com", true);

        assertThat(result.id()).isEqualTo(10L);
    }
}
