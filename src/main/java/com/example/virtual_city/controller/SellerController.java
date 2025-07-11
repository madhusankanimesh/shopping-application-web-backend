package com.example.virtual_city.controller;

import com.example.virtual_city.dto.ProductDTO;
import com.example.virtual_city.dto.ShopDTO;
import com.example.virtual_city.model.Product;
import com.example.virtual_city.model.Shop;
import com.example.virtual_city.model.User;
import com.example.virtual_city.repository.UserRepository;
import com.example.virtual_city.service.ProductService;
import com.example.virtual_city.service.ShopService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/seller/shop")
public class SellerController {

    private final ShopService shopService;
    private final ProductService productService;
    private final UserRepository userRepository;

    public SellerController(
            ShopService shopService,
            ProductService productService,
            UserRepository userRepository
    ) {
        this.shopService = shopService;
        this.productService = productService;
        this.userRepository = userRepository;
    }

    // ✅ Register a new shop
    @PostMapping("/register")
    public Shop registerShop(@AuthenticationPrincipal(errorOnInvalidType = true) UserDetails userDetails,
                             @RequestBody ShopDTO shopDTO) {
        if (userDetails == null) {
            throw new RuntimeException("User is not authenticated. Please login.");
        }
        return shopService.registerShop(userDetails.getUsername(), shopDTO);
    }

    // ✅ Add new product
    @PostMapping("/product/add")
    @PreAuthorize("hasAuthority('ROLE_SELLER')")
    public Product addProduct(@AuthenticationPrincipal UserDetails userDetails,
                              @RequestBody ProductDTO productDTO) {
        if (userDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }

        String sellerEmail = userDetails.getUsername();
        return productService.addProduct(sellerEmail, productDTO);
    }

    // ✅ Delete product
    @DeleteMapping("/product/delete/{id}")
    @PreAuthorize("hasAuthority('ROLE_SELLER')")
    public ResponseEntity<String> deleteProduct(@AuthenticationPrincipal UserDetails userDetails,
                                                @PathVariable Long id) {
        if (userDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }

        String sellerEmail = userDetails.getUsername();
        productService.deleteProduct(sellerEmail, id);
        return ResponseEntity.ok("Product deleted successfully");
    }

    // ✅ Get logged-in seller's email
    @GetMapping("/me")
    @PreAuthorize("hasAuthority('ROLE_SELLER')")
    public ResponseEntity<?> getLoggedInSeller(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not authenticated");
        }
        String email = userDetails.getUsername();
        return ResponseEntity.ok().body(java.util.Map.of("email", email));
    }

    // ✅ Get current seller's shop details
    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_SELLER')")
    public ResponseEntity<ShopDTO> getMyShop(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }

        User seller = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Seller not found"));

        Shop shop = shopService.verifySellerOwnsShop(seller);
        ShopDTO dto = convertToDTO(shop);
        return ResponseEntity.ok(dto);
    }

    // 🔧 Convert Shop Entity to DTO with dummy rating
    private ShopDTO convertToDTO(Shop shop) {
        ShopDTO dto = new ShopDTO();
        dto.setShopName(shop.getShopName());
        dto.setAddress(shop.getAddress());
        dto.setCategory(shop.getCategory());
        dto.setDistrict(shop.getDistrict());
        dto.setArea(shop.getArea());
        dto.setShopType(shop.getShopType());
        dto.setDeliveryAvailable(shop.isDeliveryAvailable());
        dto.setDescription(shop.getDescription());
        dto.setShopImages(shop.getShopImages());
        dto.setRegistrationNumber(shop.getRegistrationNumber());
        dto.setTaxNumber(shop.getTaxNumber());
        dto.setVatRegistered(shop.isVatRegistered());
        dto.setRegistrationType(shop.getRegistrationType());
        dto.setRegistrationDocuments(shop.getRegistrationDocuments());
        dto.setCashOnDelivery(shop.isCashOnDelivery());
        dto.setOnlinePayment(shop.isOnlinePayment());
        dto.setMobilePayment(shop.isMobilePayment());

        // ✅ Temporary rating info
        dto.setRating(4.5);
        dto.setReviews(123);

        Map<Integer, Integer> breakdown = new HashMap<>();
        breakdown.put(5, 70);
        breakdown.put(4, 20);
        breakdown.put(3, 7);
        breakdown.put(2, 2);
        breakdown.put(1, 1);
        dto.setRatingBreakdown(breakdown);

        return dto;
    }
}
