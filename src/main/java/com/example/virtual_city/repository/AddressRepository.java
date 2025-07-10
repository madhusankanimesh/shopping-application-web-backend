package com.example.virtual_city.repository;


import com.example.virtual_city.model.Address;
import com.example.virtual_city.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AddressRepository extends JpaRepository<Address, Long> {
    List<Address> findByUser(User user);
}
