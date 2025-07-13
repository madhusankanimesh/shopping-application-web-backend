package com.example.virtual_city.repository;

import com.example.virtual_city.model.Shop;
import com.example.virtual_city.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShopRepository extends JpaRepository<Shop, Long> {

    // All shops by a seller
    List<Shop> findBySeller(User seller);

    // Get a shop by ID (optional)
    Optional<Shop> findById(Long id);

    // Get a specific shop only if seller owns it
    Optional<Shop> findByIdAndSeller(Long id, User seller);

    // Public listing of approved shops
    List<Shop> findByApprovedTrue();
    Optional<Shop> findByIdAndApprovedTrue(Long id);

    // Only approved shop for logged-in seller
    Optional<Shop> findBySellerAndApprovedTrue(User seller);
}
