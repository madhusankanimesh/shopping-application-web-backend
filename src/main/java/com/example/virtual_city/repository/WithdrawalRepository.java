package com.example.virtual_city.repository;

import com.example.virtual_city.model.Withdrawal;
import com.example.virtual_city.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WithdrawalRepository extends JpaRepository<Withdrawal, Long> {
    List<Withdrawal> findBySeller(User seller);
}
