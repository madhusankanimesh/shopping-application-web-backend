package com.example.virtual_city.repository;

import com.example.virtual_city.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    // 🔍 Find user by adminId (used for Admin functionalities)
    Optional<User> findByAdminId(String adminId);

    // 🛒 For seller/buyer listing/search (future use)
    List<User> findByRole_Name(String roleName);

    // Optional: Find users by status (for admin filtering)
    List<User> findByStatus(String status);
}
