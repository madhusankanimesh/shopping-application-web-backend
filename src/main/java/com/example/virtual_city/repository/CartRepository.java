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

    public void saveCart(String buyerEmail, String shopId, Cart cart) {
        redisTemplate.opsForValue().set("cart:" + buyerEmail + ":" + shopId, cart);
    }

    public Optional<Cart> findCartByBuyerAndShop(String buyerEmail, String shopId) {
        return Optional.ofNullable(redisTemplate.opsForValue().get("cart:" + buyerEmail + ":" + shopId));
    }

    public void deleteCart(String buyerEmail, String shopId) {
        redisTemplate.delete("cart:" + buyerEmail + ":" + shopId);
    }

    /**
     * NEW: Scans Redis for all keys matching cart:{buyerEmail}:*
     * Returns a Map of { shopId -> Cart } for this buyer.
     */
    public Map<String, Cart> findAllCartsByBuyer(String buyerEmail) {
        String pattern = PREFIX + buyerEmail + ":*";
        // ⚠️ keys() can be slow in production; consider using a Redis Set of active shopIds instead
        Set<String> keys = redisTemplate.keys(pattern);

        if (keys == null || keys.isEmpty()) {
            return Collections.emptyMap();
        }

        // Bulk‐get all Cart objects for those keys
        List<Cart> carts = redisTemplate.opsForValue().multiGet(keys);

        Map<String, Cart> result = new HashMap<>();
        Iterator<String> keyIter = keys.iterator();
        Iterator<Cart> cartIter = carts.iterator();

        while (keyIter.hasNext() && cartIter.hasNext()) {
            String fullKey = keyIter.next();   // e.g. "cart:alice@example.com:SHOP123"
            Cart cart = cartIter.next();       // may be null if no value

            // Extract the shopId from after the last colon
            String shopId = fullKey.substring(fullKey.lastIndexOf(':') + 1);

            result.put(shopId, cart != null ? cart : new Cart());
        }
        return result;
    }

}
