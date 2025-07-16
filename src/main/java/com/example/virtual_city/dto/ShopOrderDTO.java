package com.example.virtual_city.dto;

import com.example.virtual_city.model.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO to send order details to the seller (for their shop).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShopOrderDTO {
    private Long id;
    private double totalPrice;
    private OrderStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ✅ New fields:
    private String buyerName;
    private String buyerEmail;

    private String paymentMethod;
    private String deliveryDistrict;

    // ✅ Order item summary (product name + quantity)
    private List<ItemSummaryDTO> items;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ItemSummaryDTO {
        private String productName;
        private int quantity;
    }
}
