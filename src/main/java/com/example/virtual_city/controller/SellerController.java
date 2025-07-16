package com.example.virtual_city.controller;

import com.example.virtual_city.dto.*;
import com.example.virtual_city.model.Order;
import com.example.virtual_city.model.Product;
import com.example.virtual_city.model.Shop;
import com.example.virtual_city.model.User;
import com.example.virtual_city.repository.UserRepository;
import com.example.virtual_city.service.OrderService;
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
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seller/shop")

public class SellerController {

    private final ShopService shopService;
    private final ProductService productService;
    private final UserRepository userRepository;
    private final OrderService orderService;

    public SellerController(
            ShopService shopService,
            ProductService productService,
            UserRepository userRepository,
            OrderService orderService  // ✅ Add this
    ) {
        this.shopService = shopService;
        this.productService = productService;
        this.userRepository = userRepository;
        this.orderService = orderService;  // ✅ Save it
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

    // ✅ Add a new product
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

    // ✅ Delete a product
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

    // ✅ Get logged-in seller email
    @GetMapping("/me")
    @PreAuthorize("hasAuthority('ROLE_SELLER')")
    public ResponseEntity<?> getLoggedInSeller(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not authenticated");
        }
        String email = userDetails.getUsername();
        return ResponseEntity.ok().body(Map.of("email", email));
    }

    // ✅ Get current seller's shop info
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
    @GetMapping("/orders")
    @PreAuthorize("hasAuthority('ROLE_SELLER')")
    public ResponseEntity<List<ShopOrderDTO>> getOrdersForCurrentSeller(
            @AuthenticationPrincipal UserDetails userDetails) {

        User seller = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Seller not found"));

        Shop shop = shopService.verifySellerOwnsShop(seller);;
        List<Order> orders = orderService.getOrdersByShopId(shop.getId());

        List<ShopOrderDTO> dtos = orders.stream().map(order -> {
            ShopOrderDTO dto = new ShopOrderDTO();
            dto.setId(order.getId());
            dto.setTotalPrice(order.getTotalPrice());
            dto.setStatus(order.getStatus());
            dto.setCreatedAt(order.getCreatedAt());
            dto.setUpdatedAt(order.getUpdatedAt());

            // ✅ Extra mappings
            dto.setBuyerName(order.getBuyer().getName());
            dto.setBuyerEmail(order.getBuyer().getEmail());

            dto.setPaymentMethod(order.getPayment().getMethod().name());
            dto.setDeliveryDistrict(order.getDelivery().getDistrict());

            dto.setItems(order.getItems().stream().map(item ->
                    new ShopOrderDTO.ItemSummaryDTO(item.getProductName(), item.getQuantity())
            ).toList());

            return dto;
        }).toList();

        return ResponseEntity.ok(dtos);
    }
    @PutMapping("/orders/{orderId}/status")
    @PreAuthorize("hasAuthority('ROLE_SELLER')")
    public ResponseEntity<String> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestBody UpdateStatusRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
        }

        String sellerEmail = userDetails.getUsername();
        try {
            orderService.updateOrderStatus(orderId, request.getStatus(), sellerEmail);
            return ResponseEntity.ok("Order status updated and buyer notified.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid status: " + request.getStatus());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }
    @GetMapping("/customers")
    @PreAuthorize("hasAuthority('ROLE_SELLER')")
    public ResponseEntity<List<CustomerDTO>> getCustomersForMyShop(
            @AuthenticationPrincipal UserDetails userDetails) {

        User seller = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Seller not found"));

        Shop shop = shopService.verifySellerOwnsShop(seller);
        List<CustomerDTO> customers = orderService.getDetailedCustomersForShop(shop.getId());

        return ResponseEntity.ok(customers);
    }




    // ✅ Utility to convert Shop to DTO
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
        dto.setBalance(shop.getBalance());

        // 🔧 Temporary rating breakdown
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
