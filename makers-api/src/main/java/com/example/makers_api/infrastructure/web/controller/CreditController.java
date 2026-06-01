package com.example.makers_api.infrastructure.web.controller;

import com.example.makers_api.application.port.in.ManageCreditUseCase;
import com.example.makers_api.domain.model.Credit;
import com.example.makers_api.infrastructure.security.SecurityUser;
import com.example.makers_api.infrastructure.web.dto.CreditRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/credits")
@RequiredArgsConstructor
public class CreditController {

    private final ManageCreditUseCase creditUseCase;

    @PostMapping
    public ResponseEntity<Credit> requestCredit(
            @Valid @RequestBody CreditRequest request,
            @AuthenticationPrincipal SecurityUser principal) {
        Credit credit = creditUseCase.requestCredit(principal.getEmail(), request.amount(), request.term());
        return ResponseEntity.status(HttpStatus.CREATED).body(credit);
    }

    @GetMapping("/me")
    public ResponseEntity<List<Credit>> myCredits(@AuthenticationPrincipal SecurityUser principal) {
        return ResponseEntity.ok(creditUseCase.getCreditsForUser(principal.getEmail()));
    }

    @GetMapping
    public ResponseEntity<List<Credit>> allCredits() {
        return ResponseEntity.ok(creditUseCase.getAllCredits());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Credit> getCredit(
            @PathVariable Long id,
            @AuthenticationPrincipal SecurityUser principal) {
        Credit credit = creditUseCase.getCredit(id, principal.getEmail(), principal.isAdmin());
        return ResponseEntity.ok(credit);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/approve")
    public ResponseEntity<Credit> approve(@PathVariable Long id) {
        return ResponseEntity.ok(creditUseCase.approve(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/reject")
    public ResponseEntity<Credit> reject(@PathVariable Long id) {
        return ResponseEntity.ok(creditUseCase.reject(id));
    }
}
