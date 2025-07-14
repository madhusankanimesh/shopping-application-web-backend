package com.example.virtual_city.service;

import com.example.virtual_city.model.Cart;
import com.example.virtual_city.model.CartItem;
import com.example.virtual_city.repository.CartRepository;
import com.example.virtual_city.repository.ShopRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Service
public class CartService {
    private final CartRepository cartRepository;
    private final ShopRepository shopRepository;

    public CartService(CartRepository cartRepository,
                       ShopRepository shopRepository) {
        this.cartRepository = cartRepository;
        this.shopRepository = shopRepository;
    }

    // ----- GLOBAL cart (no shop context) -----

    public Cart addToCart(String buyerEmail, CartItem item) {
        Cart cart = cartRepository
                .findCartByBuyer(buyerEmail)
                .orElse(new Cart());
        cart.getItems().put(item.getProductId(), item);
        cartRepository.saveCart(buyerEmail, cart);
        return cart;
    }

    public Cart getCartForBuyer(String buyerEmail) {
        return cartRepository
                .findCartByBuyer(buyerEmail)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart not found"));
    }

    public Cart updateCartQuantity(String buyerEmail, Long productId, int quantity) {
        Cart cart = getCartForBuyer(buyerEmail);
        CartItem cartItem = cart.getItems().get(productId);
        if (cartItem == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found in cart");
        }
        cartItem.setQuantity(quantity);
        cartRepository.saveCart(buyerEmail, cart);
        return cart;
    }

    public Cart removeItemFromCart(String buyerEmail, Long productId) {
        Cart cart = getCartForBuyer(buyerEmail);
        if (!cart.getItems().containsKey(productId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found in cart");
        }
        cart.getItems().remove(productId);
        cartRepository.saveCart(buyerEmail, cart);
        return cart;
    }

    // ----- SHOP-SCOPED cart -----

    public Cart addToCart(String buyerEmail, String shopId, CartItem item) {
        Cart cart = cartRepository
                .findCartByBuyerAndShop(buyerEmail, shopId)
                .orElse(new Cart());
        cart.getItems().put(item.getProductId(), item);
        cartRepository.saveCart(buyerEmail, shopId, cart);
        return cart;
    }

    public Cart getCartForBuyerAndShop(String buyerEmail, String shopId) {
        return cartRepository
                .findCartByBuyerAndShop(buyerEmail, shopId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart not found"));
    }

    public Map<String, Cart> getAllCartsForBuyer(String buyerEmail) {
        return cartRepository.findAllCartsByBuyer(buyerEmail);
    }

    public Cart updateCartQuantity(String buyerEmail, String shopId, Long productId, int quantity) {
        Cart cart = getCartForBuyerAndShop(buyerEmail, shopId);
        CartItem cartItem = cart.getItems().get(productId);
        if (cartItem == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found in cart");
        }
        if (quantity <= 0) {
            cart.getItems().remove(productId);
        } else {
            cartItem.setQuantity(quantity);
        }
        cartRepository.saveCart(buyerEmail, shopId, cart);
        return cart;
    }

    public Cart removeItemFromCart(String buyerEmail, String shopId, Long productId) {
        Cart cart = getCartForBuyerAndShop(buyerEmail, shopId);
        if (!cart.getItems().containsKey(productId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found in cart");
        }
        cart.getItems().remove(productId);
        cartRepository.saveCart(buyerEmail, shopId, cart);
        return cart;
    }

    public void clearCart(String buyerEmail, String shopId) {
        cartRepository.deleteCart(buyerEmail, shopId);
    }
}
