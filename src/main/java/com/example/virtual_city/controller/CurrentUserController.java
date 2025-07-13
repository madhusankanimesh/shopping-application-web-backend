package com.example.virtual_city.controller;

import com.example.virtual_city.dto.AddressDTO;
import com.example.virtual_city.dto.BuyerProfileUpdateDTO;
import com.example.virtual_city.model.User;
import com.example.virtual_city.repository.UserRepository;
import com.example.virtual_city.service.AddressService;
import com.example.virtual_city.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class CurrentUserController {

    private final UserRepository userRepository;
    private final UserService userService;
    private final AddressService addressService;

    public CurrentUserController(UserRepository userRepository, UserService userService, AddressService addressService) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.addressService = addressService;
    }

    @GetMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    public User getCurrentUser(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    @PutMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    public User updateUserProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody BuyerProfileUpdateDTO updateDto) {
        if (userDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        return userService.updateUserProfile(userDetails.getUsername(), updateDto);
    }

    @GetMapping("/addresses")
    @PreAuthorize("isAuthenticated()")
    public List<AddressDTO> listAddresses(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        return addressService.getAddressesForUser(userDetails.getUsername());
    }

    @PostMapping("/addresses")
    @PreAuthorize("isAuthenticated()")
    public AddressDTO createAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody AddressDTO dto) {
        if (userDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        return addressService.addAddress(userDetails.getUsername(), dto);
    }

    @PutMapping("/addresses/{id}")
    @PreAuthorize("isAuthenticated()")
    public AddressDTO updateAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @RequestBody AddressDTO dto) {
        if (userDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        return addressService.updateAddress(userDetails.getUsername(), id, dto);
    }

    @DeleteMapping("/addresses/{id}")
    @PreAuthorize("isAuthenticated()")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        if (userDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        addressService.deleteAddress(userDetails.getUsername(), id);
    }
}
