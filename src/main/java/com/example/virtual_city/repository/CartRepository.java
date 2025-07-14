package com.example.virtual_city.repository;

import com.example.virtual_city.model.Cart;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class CartRepository {
    private static final String PREFIX = "cart:";
    private final RedisTemplate<String, Cart> redisTemplate;

    public CartRepository(RedisTemplate<String, Cart> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Shop-scoped save.
     */
    public void saveCart(String buyerEmail, String shopId, Cart cart) {
        redisTemplate.opsForValue().set(PREFIX + buyerEmail + ":" + shopId, cart);
    }

    /**
     * Global save (no shop context).
     */
    public void saveCart(String buyerEmail, Cart cart) {
        redisTemplate.opsForValue().set(PREFIX + buyerEmail, cart);
    }

    /**
     * Find the global cart for a buyer.
     */
    public Optional<Cart> findCartByBuyer(String buyerEmail) {
        return Optional.ofNullable(
                redisTemplate.opsForValue().get(PREFIX + buyerEmail)
        );
    }

    /**
     * Find the shop-scoped cart for a buyer.
     */
    public Optional<Cart> findCartByBuyerAndShop(String buyerEmail, String shopId) {
        return Optional.ofNullable(
                redisTemplate.opsForValue().get(PREFIX + buyerEmail + ":" + shopId)
        );
    }

    /**
     * Delete the shop-scoped cart.
     */
    public void deleteCart(String buyerEmail, String shopId) {
        redisTemplate.delete(PREFIX + buyerEmail + ":" + shopId);
    }

    /**
     * Scan Redis for all carts of this buyer and return a map of {shopId → Cart}.
     */
    public Map<String, Cart> findAllCartsByBuyer(String buyerEmail) {
        String pattern = PREFIX + buyerEmail + ":*";
        Set<String> keys = redisTemplate.keys(pattern);
        if (keys == null || keys.isEmpty()) {
            return Collections.emptyMap();
        }

        List<Cart> carts = redisTemplate.opsForValue().multiGet(keys);
        Map<String, Cart> result = new HashMap<>();

        Iterator<String> keyIter = keys.iterator();
        Iterator<Cart> cartIter = carts.iterator();
        while (keyIter.hasNext() && cartIter.hasNext()) {
            String fullKey = keyIter.next();    // e.g. "cart:alice@example.com:SHOP123"
            Cart cart = cartIter.next();
            String shopId = fullKey.substring(fullKey.lastIndexOf(':') + 1);
            result.put(shopId, cart != null ? cart : new Cart());
        }
        return result;
    }
}
