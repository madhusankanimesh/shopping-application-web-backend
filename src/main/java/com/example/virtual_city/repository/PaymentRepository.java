package com.example.virtual_city.repository;

import com.example.virtual_city.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment,Long> {}
