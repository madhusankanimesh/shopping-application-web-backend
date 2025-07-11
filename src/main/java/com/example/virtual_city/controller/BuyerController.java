package com.example.virtual_city.controller;

import com.example.virtual_city.model.Cart;
import com.example.virtual_city.model.CartItem;
import com.example.virtual_city.service.CartService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/buyer/cart")
public class BuyerController {

    private final CartService cartService;

    public BuyerController(CartService cartService) {
        this.cartService = cartService;
    }

    // 👉 NEW: fetch every (shopId → cart) for the authenticated buyer
    @GetMapping
    @PreAuthorize("hasRole('ROLE_BUYER')")
    public Map<String, Cart> getAllCarts(
            @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        // returns JSON like { "SHOP001": { items: { ... } }, "SHOP002": { ... } }
        return cartService.getAllCartsForBuyer(userDetails.getUsername());
    }

    // Add an item to a specific shop's cart
    @PostMapping("/{shopId}/items")
    @PreAuthorize("hasRole('ROLE_BUYER')")
    public Cart addToCart(
            @PathVariable String shopId,
            @RequestBody CartItem item,
            @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            throw new RuntimeException("User not authenticated");
        }
        return cartService.addToCart(userDetails.getUsername(), shopId, item);
    }

    // Update the quantity of an item in a specific shop's cart
    @PutMapping("/{shopId}/items/{productId}")
    @PreAuthorize("hasRole('ROLE_BUYER')")
    public Cart updateCartQuantity(
            @PathVariable String shopId,
            @PathVariable Long productId,
            @RequestParam int quantity,
            @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            throw new RuntimeException("User not authenticated");
        }
        return cartService.updateCartQuantity(userDetails.getUsername(), shopId, productId, quantity);
    }

    // Get the cart for a specific shop
    @GetMapping("/{shopId}")
    @PreAuthorize("hasRole('ROLE_BUYER')")
    public Cart getCart(
            @PathVariable String shopId,
            @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            throw new RuntimeException("User not authenticated");
        }
        return cartService.getCartForBuyerAndShop(userDetails.getUsername(), shopId);
    }

    // Clear the cart for a specific shop
    @DeleteMapping("/{shopId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_BUYER')")
    public void clearCart(
            @PathVariable String shopId,
            @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            throw new RuntimeException("User not authenticated");
        }
        cartService.clearCart(userDetails.getUsername(), shopId);
    }
    // Remove an item from a specific shop's cart
    @DeleteMapping("/{shopId}/items/{productId}")
    @PreAuthorize("hasRole('ROLE_BUYER')")
    public Cart removeItem(
            @PathVariable String shopId,
            @PathVariable Long productId,
            @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        return cartService.removeItemFromCart(
                userDetails.getUsername(), shopId, productId);
    }
}
