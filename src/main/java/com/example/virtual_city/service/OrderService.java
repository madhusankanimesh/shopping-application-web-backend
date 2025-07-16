package com.example.virtual_city.service;


import com.example.virtual_city.dto.*;
import com.example.virtual_city.model.*;
import com.example.virtual_city.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrderService {
    private final UserRepository userRepo;
    private final OrderRepository orderRepo;
    private final CartService cartService; // to clear cart at end
    private final ProductService productService;
    private final ShopRepository  shopRepo;
    private final EmailService emailService;


    public OrderService(UserRepository userRepo,
                        OrderRepository orderRepo,
                        CartService cartService,
                        ProductService productService,
                        ShopRepository shopRepo,
                        EmailService emailService) {
        this.userRepo   = userRepo;
        this.orderRepo  = orderRepo;
        this.cartService= cartService;
        this.productService = productService;
        this.shopRepo = shopRepo;
        this.emailService = emailService;
    }

    @Transactional
    public OrderResponseDTO placeOrder(String buyerEmail, OrderRequestDTO req) {
        User buyer = userRepo.findByEmail(buyerEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 2) look up shop
        Shop shop = shopRepo.findById(req.getShopId())
                .orElseThrow(() -> new RuntimeException("Shop not found"));


        Order order = new Order();
        order.setBuyer(buyer);
        order.setShop(shop);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);

        // map items
        double total = 0;
        for (OrderItemDTO itemDto : req.getItems()) {
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProductId(itemDto.getProductId());
            // for name & price, you’d fetch the Product entity here:
            Product p = productService.getEntity(itemDto.getProductId());
            item.setProductName(p.getProductName()); // TODO
            item.setUnitPrice(p.getPrice());   // TODO
            item.setQuantity(itemDto.getQuantity());
            total += item.getUnitPrice() * item.getQuantity();
            order.getItems().add(item);
        }
        order.setTotalPrice(total);

        // delivery
        OrderDelivery del = new OrderDelivery();
        del.setOrder(order);
        del.setStreet(req.getDelivery().getStreet());
        del.setArea(req.getDelivery().getArea());
        del.setDistrict(req.getDelivery().getDistrict());
        del.setPostalCode(req.getDelivery().getPostalCode());
        del.setCountry(req.getDelivery().getCountry());
        del.setContactPhone(req.getDelivery().getContactPhone());
        del.setContactPhone(req.getDelivery().getContactPhone());
        // … copy other address/contact fields …
        order.setDelivery(del);

        // payment
        Payment pay = new Payment();
        pay.setOrder(order);
        pay.setMethod(req.getPayment().getMethod());
        pay.setAmount(total);
        pay.setPaymentStatus(OrderStatus.PENDING);
        order.setPayment(pay);

        // initial status log
        OrderStatusLog log = new OrderStatusLog();
        log.setOrder(order);
        log.setStatus(OrderStatus.PENDING);
        log.setChangedAt(LocalDateTime.now());
        order.getStatusLogs().add(log);

        // save everything
        Order saved = orderRepo.save(order);
        //Email sending
        // … after Order saved = orderRepo.save(order); …
        // 1️⃣ Notify buyer that the order is now PENDING
        String to = buyer.getEmail();
        String subject = "Order #" + saved.getId() + " Placed – Pending";
        String body = String.format(
                """
                        Hello %s,
                        
                        Your order #%d has been placed successfully and is currently PENDING.
                        We’ll let you know as soon as the status changes.
                        
                        Thank you for shopping with us!""",
                buyer.getName(),
                saved.getId()
        );
        emailService.sendEmail(to, subject, body);  // ◆ send email


        // clear the cart now that order is placed
        //cartService.clearCart(buyerEmail);

        // convert to DTO (you’d write a mapper similarly to your other services)
        OrderResponseDTO resp = new OrderResponseDTO();
        resp.setId(saved.getId());
        resp.setTotalPrice(saved.getTotalPrice());
        resp.setStatus(saved.getStatus().name());
        resp.setCreatedAt(saved.getCreatedAt());
        resp.setUpdatedAt(saved.getUpdatedAt());
        // … map items, delivery, payment, logs …

        return resp;
    }
    public List<Order> getOrdersByShopId(Long shopId) {
        Shop shop = shopRepo.findById(shopId)
                .orElseThrow(() -> new RuntimeException("Shop not found with id: " + shopId));

        return orderRepo.findByShop(shop);
    }
    @Transactional
    public void updateOrderStatus(Long orderId, String newStatusStr, String sellerEmail) {
        Order order = orderRepo.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Verify seller owns the shop
        User seller = userRepo.findByEmail(sellerEmail)
                .orElseThrow(() -> new RuntimeException("Seller not found"));

        if (!order.getShop().getSeller().getId().equals(seller.getId())) {
            throw new RuntimeException("Unauthorized: You do not own this shop.");
        }

        // Parse and update status
        OrderStatus newStatus = OrderStatus.valueOf(newStatusStr.toUpperCase());
        order.setStatus(newStatus);
        order.setUpdatedAt(LocalDateTime.now());

        // Add log
        OrderStatusLog log = new OrderStatusLog();
        log.setOrder(order);
        log.setStatus(newStatus);
        log.setChangedAt(LocalDateTime.now());
        order.getStatusLogs().add(log);
        // ✅ Auto-update shop balance if status is SHIPPED
        if (newStatus == OrderStatus.SHIPPED) {
            Shop shop = order.getShop();
            double currentBalance = shop.getBalance();
            double newBalance = currentBalance + order.getTotalPrice();
            shop.setBalance(newBalance);
            shopRepo.save(shop); // ✅ persist the updated balance
        }


        orderRepo.save(order);

        // Send email to buyer
        User buyer = order.getBuyer();
        String subject = "Order #" + orderId + " Status Updated – " + newStatus.name();
        String body = String.format(
                """
                <html><body>
                <h3>Hello %s,</h3>
                <p>Your order <strong>#%d</strong> has been updated to <strong>%s</strong>.</p>
                <p>Thank you for shopping with us!</p>
                </body></html>
                """,
                buyer.getName(),
                order.getId(),
                newStatus.name()
        );


        emailService.sendEmail(buyer.getEmail(), subject, body);
    }
    public List<CustomerDTO> getDetailedCustomersForShop(Long shopId) {
        List<Order> orders = orderRepo.findByShopId(shopId);

        // Group orders by buyer
        Map<User, List<Order>> grouped = orders.stream()
                .collect(Collectors.groupingBy(Order::getBuyer));

        return grouped.entrySet().stream().map(entry -> {
            User buyer = entry.getKey();
            List<Order> buyerOrders = entry.getValue();

            CustomerDTO dto = new CustomerDTO();
            dto.setName(buyer.getName());
            dto.setEmail(buyer.getEmail());
            dto.setProfilePicture(buyer.getProfilePictureUrl());
            dto.setLastLogin(buyer.getLastLogin());
            dto.setOrderCount(buyerOrders.size());

            return dto;
        }).toList();
    }




    // TODO: add methods to fetch orders and update status, each logging to OrderStatusLog
}
