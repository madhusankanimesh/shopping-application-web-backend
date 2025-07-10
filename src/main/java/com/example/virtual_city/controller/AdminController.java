package com.example.virtual_city.controller;

import com.example.virtual_city.model.Shop;
import com.example.virtual_city.service.ShopService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final ShopService shopService;

    @Autowired
    public AdminController(ShopService shopService) {
        this.shopService = shopService;
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public String getAdminDashboard() {
        return "Admin Dashboard - Access Restricted to Admins";
    }

    /**
     * ✅ Approve or reject a shop
     * Example: PUT /api/admin/shop/15/approval?approve=true
     */
    @PutMapping("/shop/{shopId}/approval")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Shop> updateShopApproval(
            @PathVariable Long shopId,
            @RequestParam boolean approve
    ) {
        Shop updatedShop = shopService.updateShopApproval(shopId, approve);
        return ResponseEntity.ok(updatedShop);
    }
}
