package com.example.virtual_city.controller;

import com.example.virtual_city.dto.BankAccountDTO;
import com.example.virtual_city.dto.WithdrawalRequestDTO;
import com.example.virtual_city.dto.WithdrawalResponseDTO;
import com.example.virtual_city.model.BankAccount;
import com.example.virtual_city.model.Withdrawal;
import com.example.virtual_city.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/seller/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/bank-account/{shopId}")
    @PreAuthorize("hasAuthority('ROLE_SELLER')")
    public ResponseEntity<BankAccount> addBankAccount(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long shopId,
            @RequestBody @Valid BankAccountDTO dto) {
        return ResponseEntity.ok(paymentService.addBankAccount(user.getUsername(), shopId, dto));
    }

    @PostMapping("/withdraw")
    @PreAuthorize("hasAuthority('ROLE_SELLER')")
    public ResponseEntity<WithdrawalResponseDTO> requestWithdrawal(
            @AuthenticationPrincipal UserDetails user,
            @RequestBody @Valid WithdrawalRequestDTO dto) {
        return ResponseEntity.ok(paymentService.requestWithdrawal(user.getUsername(), dto));
    }

    @GetMapping("/history")
    @PreAuthorize("hasAuthority('ROLE_SELLER')")
    public ResponseEntity<List<Withdrawal>> getWithdrawalHistory(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok((List<Withdrawal>) paymentService.getWithdrawals(user.getUsername()));
    }
}
