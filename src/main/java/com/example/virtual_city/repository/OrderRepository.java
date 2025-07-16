package com.example.virtual_city.repository;

import com.example.virtual_city.model.*;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByBuyer(User buyer);  // ✅ For buyer
    List<Order> findByShop(Shop shop);
    List<Order> findByShopId(Long shopId);
// ✅ For seller

    @Query("SELECT DISTINCT o.buyer FROM Order o WHERE o.shop.id = :shopId")
    List<User> findDistinctBuyersByShopId(@Param("shopId") Long shopId);

} 