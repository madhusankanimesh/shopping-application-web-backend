//Create API to fetch user profile after login
package com.example.virtual_city.controller;


import com.example.virtual_city.dto.AddressDTO;
import com.example.virtual_city.dto.BuyerProfileUpdateDTO;
import com.example.virtual_city.model.User;
import com.example.virtual_city.repository.UserRepository;
import com.example.virtual_city.service.AddressService;
import com.example.virtual_city.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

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
    public User getCurrentUser(@AuthenticationPrincipal UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
    }

    @PutMapping("/profile")
    public User updateUserProfile(@AuthenticationPrincipal UserDetails userDetails,
                                  @RequestBody BuyerProfileUpdateDTO updateDto) {
        return userService.updateUserProfile(userDetails.getUsername(), updateDto);
    }

    @GetMapping("/addresses")
    public List<AddressDTO> list(@AuthenticationPrincipal UserDetails user) {
        return addressService.getAddressesForUser(user.getUsername());
    }

    @PostMapping("/addresses")
    public AddressDTO create(@AuthenticationPrincipal UserDetails user,
                             @RequestBody AddressDTO dto) {
        return addressService.addAddress(user.getUsername(), dto);
    }

    @PutMapping("/addresses/{id}")
    public AddressDTO update(@AuthenticationPrincipal UserDetails user,
                             @PathVariable Long id,
                             @RequestBody AddressDTO dto) {
        return addressService.updateAddress(user.getUsername(), id, dto);
    }

    @DeleteMapping("/addresses/{id}")
    public void delete(@AuthenticationPrincipal UserDetails user,
                       @PathVariable Long id) {
        addressService.deleteAddress(user.getUsername(), id);
    }




}
