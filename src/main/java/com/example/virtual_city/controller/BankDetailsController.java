package com.example.virtual_city.controller;

import com.example.virtual_city.dto.BankDetailsDTO;
import com.example.virtual_city.model.User;
import com.example.virtual_city.service.BankDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/seller/bank-details")
@RequiredArgsConstructor
public class BankDetailsController {

    private final BankDetailsService bankDetailsService;

    @PostMapping

    public void submitBankDetails(@RequestBody BankDetailsDTO dto,
                                  Principal principal) {
        bankDetailsService.addBankDetails(principal.getName(), dto);
    }
    @GetMapping
    public BankDetailsDTO getBankDetails(Principal principal) {
        return bankDetailsService.getBankDetails(principal.getName());
    }
    @PutMapping
    public void updateBankDetails(@RequestBody BankDetailsDTO dto,
                                  Principal principal) {
        bankDetailsService.updateBankDetails(principal.getName(), dto);
    }



}
