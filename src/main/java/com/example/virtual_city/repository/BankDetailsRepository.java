package com.example.virtual_city.repository;

import com.example.virtual_city.model.BankDetails;
import com.example.virtual_city.model.Shop;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BankDetailsRepository extends JpaRepository<BankDetails, Long> {
    Optional<BankDetails> findByShop(Shop shop);
    boolean existsByShop(Shop shop);
}
