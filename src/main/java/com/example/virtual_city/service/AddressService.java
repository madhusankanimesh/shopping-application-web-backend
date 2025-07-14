package com.example.virtual_city.service;


import com.example.virtual_city.dto.AddressDTO;
import com.example.virtual_city.model.Address;
import com.example.virtual_city.model.User;
import com.example.virtual_city.repository.AddressRepository;
import com.example.virtual_city.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AddressService {
    private final AddressRepository addressRepo;
    private final UserRepository userRepo;

    public AddressService(AddressRepository addressRepo,
                          UserRepository userRepo) {
        this.addressRepo = addressRepo;
        this.userRepo    = userRepo;
    }

    /** Convert entity → DTO */
    private AddressDTO toDto(Address addr) {
        AddressDTO dto = new AddressDTO();
        dto.setId(addr.getId());
        dto.setStreet(addr.getStreet());
        dto.setArea(addr.getArea());
        dto.setDistrict(addr.getDistrict());
        dto.setPostalCode(addr.getPostalCode());
        dto.setCountry(addr.getCountry());
        return dto;
    }

    /** Convert DTO → entity (for both new and existing) */
    private void copyDtoToEntity(AddressDTO dto, Address addr) {
        addr.setStreet(dto.getStreet());
        addr.setArea(dto.getArea());
        addr.setDistrict(dto.getDistrict());
        addr.setPostalCode(dto.getPostalCode());
        addr.setCountry(dto.getCountry());
    }

    /** List all addresses for a user */
    @Transactional(readOnly = true)
    public List<AddressDTO> getAddressesForUser(String email) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return addressRepo.findByUser(user)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /** Add a new address */
    @Transactional
    public AddressDTO addAddress(String email, AddressDTO dto) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Address addr = new Address();
        copyDtoToEntity(dto, addr);
        addr.setUser(user);
        Address saved = addressRepo.save(addr);
        return toDto(saved);
    }

    /** Update an existing address by ID */
    @Transactional
    public AddressDTO updateAddress(String email, Long id, AddressDTO dto) {
        Address addr = addressRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Address not found"));
        // ensure the address belongs to this user
        if (!addr.getUser().getEmail().equals(email)) {
            throw new RuntimeException("Not your address");
        }
        copyDtoToEntity(dto, addr);
        return toDto(addressRepo.save(addr));
    }

    /** Delete an address */
    @Transactional
    public void deleteAddress(String email, Long id) {
        Address addr = addressRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Address not found"));
        if (!addr.getUser().getEmail().equals(email)) {
            throw new RuntimeException("Not your address");
        }
        addressRepo.delete(addr);
    }
}
