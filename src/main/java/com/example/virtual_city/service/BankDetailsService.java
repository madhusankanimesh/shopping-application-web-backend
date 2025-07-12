package com.example.virtual_city.service;

import com.example.virtual_city.dto.BankDetailsDTO;
import com.example.virtual_city.model.*;
import com.example.virtual_city.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BankDetailsService {

    private final UserRepository userRepository;
    private final ShopRepository shopRepository;
    private final BankDetailsRepository bankDetailsRepo;

    public void addBankDetails(String email, BankDetailsDTO dto) {
        User seller = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Seller not found"));

        Shop shop = shopRepository.findBySellerAndApprovedTrue(seller)
                .orElseThrow(() -> new RuntimeException("Approved shop not found"));

        if (bankDetailsRepo.existsByShop(shop)) {
            throw new RuntimeException("Bank details already submitted for this shop");
        }

        BankDetails bankDetails = BankDetails.builder()
                .bankName(dto.getBankName())
                .bankCode(dto.getBankCode())
                .branchName(dto.getBranchName())
                .accountHolderName(dto.getAccountHolderName())
                .accountNumber(dto.getAccountNumber())
                .shop(shop)
                .build();

        bankDetailsRepo.save(bankDetails);
    }
    public BankDetailsDTO getBankDetails(String email) {
        User seller = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Seller not found"));

        Shop shop = shopRepository.findBySellerAndApprovedTrue(seller)
                .orElseThrow(() -> new RuntimeException("Approved shop not found"));

        BankDetails bankDetails = bankDetailsRepo.findByShop(shop)
                .orElseThrow(() -> new RuntimeException("Bank details not found"));

        BankDetailsDTO dto = new BankDetailsDTO();
        dto.setBankName(bankDetails.getBankName());
        dto.setBankCode(bankDetails.getBankCode());
        dto.setBranchName(bankDetails.getBranchName());
        dto.setAccountHolderName(bankDetails.getAccountHolderName());
        dto.setAccountNumber(bankDetails.getAccountNumber());

        return dto;
    }
    public void updateBankDetails(String email, BankDetailsDTO dto) {
        User seller = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Seller not found"));

        Shop shop = shopRepository.findBySellerAndApprovedTrue(seller)
                .orElseThrow(() -> new RuntimeException("Approved shop not found"));

        BankDetails bankDetails = bankDetailsRepo.findByShop(shop)
                .orElseThrow(() -> new RuntimeException("Bank details not found"));

        // Update fields
        bankDetails.setBankName(dto.getBankName());
        bankDetails.setBankCode(dto.getBankCode());
        bankDetails.setBranchName(dto.getBranchName());
        bankDetails.setAccountHolderName(dto.getAccountHolderName());
        bankDetails.setAccountNumber(dto.getAccountNumber());

        bankDetailsRepo.save(bankDetails);
    }


}
