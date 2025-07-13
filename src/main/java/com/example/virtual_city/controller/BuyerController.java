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
@RequestMapping("/api/buyer")
public class BuyerController {

    private final CartService cartService;

    public BuyerController(CartService cartService) {
        this.cartService = cartService;
    }


    @GetMapping("/dashboard")
    @PreAuthorize("hasAuthority('ROLE_BUYER')")
    public String getBuyerDashboard() {
        return "Buyer Dashboard - Access Restricted to Buyers";
    }

    // --- Cart endpoints ---

    // 1) Add to cart without shop context
    @PostMapping("/cart/add")
    @PreAuthorize("hasAuthority('ROLE_BUYER')")
    public Cart addToCart(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody CartItem cartItem
    ) {
        if (userDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        return cartService.addToCart(userDetails.getUsername(), cartItem);
    }

    // 2) Add to a specific shop’s cart (yours)
    @PostMapping("/cart/{shopId}/items")
    @PreAuthorize("hasAuthority('ROLE_BUYER')")
    public Cart addToShopCart(
            @PathVariable String shopId,
            @RequestBody CartItem item,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        return cartService.addToCart(userDetails.getUsername(), shopId, item);
    }

    // 3) Get unified cart for buyer
    @GetMapping("/cart")
    @PreAuthorize("hasAuthority('ROLE_BUYER')")
    public Cart getCart(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        return cartService.getCartForBuyer(userDetails.getUsername());
    }

    // 4) Get every shop’s cart for buyer (yours)
    @GetMapping("/carts")
    @PreAuthorize("hasAuthority('ROLE_BUYER')")
    public Map<String, Cart> getAllCarts(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        return cartService.getAllCartsForBuyer(userDetails.getUsername());
    }

    // 5) Get cart for a specific shop
    @GetMapping("/cart/{shopId}")
    @PreAuthorize("hasAuthority('ROLE_BUYER')")
    public Cart getShopCart(
            @PathVariable String shopId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        return cartService.getCartForBuyerAndShop(userDetails.getUsername(), shopId);
    }

    // 6) Update quantity without shop context
    @PutMapping("/cart/update")
    @PreAuthorize("hasAuthority('ROLE_BUYER')")
    public Cart updateCartQuantity(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam Long productId,
            @RequestParam int quantity
    ) {
        if (userDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        return cartService.updateCartQuantity(userDetails.getUsername(), productId, quantity);
    }

    // 7) Update quantity in a specific shop’s cart (yours)
    @PutMapping("/cart/{shopId}/items/{productId}")
    @PreAuthorize("hasAuthority('ROLE_BUYER')")
    public Cart updateShopCartItem(
            @PathVariable String shopId,
            @PathVariable Long productId,
            @RequestParam int quantity,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        return cartService.updateCartQuantity(userDetails.getUsername(), shopId, productId, quantity);
    }

    // 8) Clear a specific shop’s cart (yours)
    @DeleteMapping("/cart/{shopId}")
    @PreAuthorize("hasAuthority('ROLE_BUYER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearShopCart(
            @PathVariable String shopId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        cartService.clearCart(userDetails.getUsername(), shopId);
    }

    // 9) Remove item without shop context (Lingaraj)
    @DeleteMapping("/cart/remove")
    @PreAuthorize("hasAuthority('ROLE_BUYER')")
    public Cart removeFromCart(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam Long productId
    ) {
        if (userDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        return cartService.removeItemFromCart(userDetails.getUsername(), productId);
    }

    // 10) Remove item in a specific shop’s cart (yours)
    @DeleteMapping("/cart/{shopId}/items/{productId}")
    @PreAuthorize("hasAuthority('ROLE_BUYER')")
    public Cart removeShopCartItem(
            @PathVariable String shopId,
            @PathVariable Long productId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        return cartService.removeItemFromCart(userDetails.getUsername(), shopId, productId);
    }
}
