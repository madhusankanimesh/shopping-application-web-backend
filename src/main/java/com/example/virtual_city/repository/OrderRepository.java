package com.example.virtual_city.repository;

import com.example.virtual_city.model.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order,Long> {
    List<Order> findByBuyer(User buyer);
}

