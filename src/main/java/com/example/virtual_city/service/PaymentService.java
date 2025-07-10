package com.example.virtual_city.service;

import com.example.virtual_city.dto.BankAccountDTO;
import com.example.virtual_city.dto.WithdrawalRequestDTO;
import com.example.virtual_city.dto.WithdrawalResponseDTO;
import com.example.virtual_city.model.BankAccount;
import com.example.virtual_city.model.BankAccountType;
import com.example.virtual_city.model.Shop;
import com.example.virtual_city.model.User;
import com.example.virtual_city.model.Withdrawal;
import com.example.virtual_city.repository.BankAccountRepository;
import com.example.virtual_city.repository.ShopRepository;
import com.example.virtual_city.repository.UserRepository;
import com.example.virtual_city.repository.WithdrawalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final BankAccountRepository bankAccountRepository;
    private final WithdrawalRepository withdrawalRepository;
    private final UserRepository userRepository;
    private final ShopRepository shopRepository;

    public BankAccount addBankAccount(String sellerEmail, Long shopId, BankAccountDTO dto) {
        User seller = getUserByEmail(sellerEmail);
        Shop shop = getSellerShopById(seller, shopId);

        // Validate that this type of bank account does not already exist for this shop
        boolean exists = bankAccountRepository.existsByShopAndType(shop, dto.getType());
        if (exists) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    dto.getType() + " bank account already exists for this shop");
        }

        BankAccount account = new BankAccount();
        account.setAccountHolderName(dto.getAccountHolderName());
        account.setAccountNumber(dto.getAccountNumber());
        account.setBankName(dto.getBankName());
        account.setBranchCode(dto.getBranchCode());
        account.setBranchNumber(dto.getBranchNumber());
        account.setSeller(seller);
        account.setShop(shop);
        account.setType(dto.getType());

        return bankAccountRepository.save(account);
    }

    public WithdrawalResponseDTO requestWithdrawal(String sellerEmail, WithdrawalRequestDTO dto) {
        User seller = getUserByEmail(sellerEmail);
        BankAccount account = bankAccountRepository.findById(dto.getBankAccountId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bank account not found"));

        if (!account.getSeller().getId().equals(seller.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unauthorized access to this bank account");
        }

        Withdrawal withdrawal = new Withdrawal();
        withdrawal.setAmount(dto.getAmount());
        withdrawal.setBankAccount(account);
        withdrawal.setSeller(seller);
        withdrawal.setShop(account.getShop());
        withdrawal.setStatus("PENDING");
        withdrawal.setRequestDate(LocalDateTime.now());
        withdrawal.setReference("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        Withdrawal saved = withdrawalRepository.save(withdrawal);

        WithdrawalResponseDTO response = new WithdrawalResponseDTO();
        response.setReference(saved.getReference());
        response.setAmount(saved.getAmount());
        response.setBankName(account.getBankName());
        response.setStatus(saved.getStatus());
        response.setRequestDate(saved.getRequestDate());
        return response;
    }

    public List<Withdrawal> getWithdrawals(String sellerEmail) {
        User seller = getUserByEmail(sellerEmail);
        return withdrawalRepository.findBySeller(seller);
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Seller not found"));
    }

    private Shop getSellerShopById(User seller, Long shopId) {
        return shopRepository.findByIdAndSeller(shopId, seller)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shop not found"));
    }
}
