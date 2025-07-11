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

    public CartService(CartRepository cartRepository, ShopRepository shopRepository) {
        this.cartRepository = cartRepository;
        this.shopRepository = shopRepository;
    }

    public Cart addToCart(String buyerEmail, String shopId, CartItem cartItem) {
        Cart cart = cartRepository.findCartByBuyerAndShop(buyerEmail, shopId).orElse(new Cart());
        cart.getItems().put(cartItem.getProductId(), cartItem);
        cartRepository.saveCart(buyerEmail, shopId, cart);
        return cart;
    }

    public Cart getCartForBuyerAndShop(String buyerEmail, String shopId) {
        return cartRepository.findCartByBuyerAndShop(buyerEmail, shopId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart not found"));
    }
    public Map<String, Cart> getAllCartsForBuyer(String buyerEmail) {
        return cartRepository.findAllCartsByBuyer(buyerEmail);
    }

    // Remove an item from a specific shop’s cart
    public Cart removeItemFromCart(String buyerEmail, String shopId, Long productId) {
        // load the right cart
        Cart cart = cartRepository
                .findCartByBuyerAndShop(buyerEmail, shopId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart not found"));

        if (!cart.getItems().containsKey(productId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Product not found in cart");
        }

        cart.getItems().remove(productId);
        // save back under the same buyer+shop key
        cartRepository.saveCart(buyerEmail, shopId, cart);
        return cart;
    }

    // Update quantity in a specific shop’s cart
    public Cart updateCartQuantity(String buyerEmail, String shopId,
                                   Long productId, int quantity) {
        Cart cart = cartRepository
                .findCartByBuyerAndShop(buyerEmail, shopId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart not found"));

        CartItem cartItem = cart.getItems().get(productId);
        if (cartItem == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Product not found in cart");
        }

        if (quantity <= 0) {
            cart.getItems().remove(productId);
        } else {
            cartItem.setQuantity(quantity);
        }
        cartRepository.saveCart(buyerEmail, shopId, cart);
        return cart;
    }

    /** Clears the entire cart once an order is placed */
    public void clearCart(String buyerEmail, String shopId) {
        cartRepository.deleteCart(buyerEmail, shopId);
    }






}

