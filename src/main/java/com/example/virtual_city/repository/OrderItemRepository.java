package com.example.virtual_city.repository;

import com.example.virtual_city.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem,Long> {}
