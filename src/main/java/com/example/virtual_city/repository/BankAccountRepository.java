package com.example.virtual_city.repository;

import com.example.virtual_city.model.BankAccount;
import com.example.virtual_city.model.BankAccountType;
import com.example.virtual_city.model.Shop;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {
    boolean existsByShopAndType(Shop shop, BankAccountType type);
}
