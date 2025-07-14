package com.example.virtual_city.model;


import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "orders")
public class Order {
    @Id @GeneratedValue private Long id;

    // link to the buyer
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="user_id")
    private User buyer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shop_id", nullable = false)
    private Shop shop;



    // snapshot of total at purchase
    private double totalPrice;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // child collections
    @OneToMany(mappedBy="order", cascade=CascadeType.ALL, orphanRemoval=true)
    private List<OrderItem> items = new ArrayList<>();

    @OneToOne(mappedBy="order", cascade=CascadeType.ALL, orphanRemoval=true)
    private OrderDelivery delivery;

    @OneToOne(mappedBy="order", cascade=CascadeType.ALL, orphanRemoval=true)
    private Payment payment;

    @OneToMany(mappedBy="order", cascade=CascadeType.ALL, orphanRemoval=true)
    private List<OrderStatusLog> statusLogs = new ArrayList<>();

    // ─── Getters / setters below ──────────────────────────────────────────

    public Long getId() { return id; }


    public User getBuyer() { return buyer; }
    public void setBuyer(User buyer) { this.buyer = buyer; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }

    public OrderDelivery getDelivery() { return delivery; }
    public void setDelivery(OrderDelivery delivery) {
        this.delivery = delivery;
        delivery.setOrder(this); // link back
    }

    public Payment getPayment() { return payment; }
    public void setPayment(Payment payment) {
        this.payment = payment;
        payment.setOrder(this);
    }

    public List<OrderStatusLog> getStatusLogs() { return statusLogs; }
    public void setStatusLogs(List<OrderStatusLog> statusLogs) {
        this.statusLogs = statusLogs;
        statusLogs.forEach(log -> log.setOrder(this));
    }



    public Shop getShop() {
        return shop;
    }

    public void setShop(Shop shop) {
        this.shop = shop;
    }
}
