package com.example.virtual_city.controller;


import com.example.virtual_city.dto.OrderRequestDTO;
import com.example.virtual_city.dto.OrderResponseDTO;
import com.example.virtual_city.service.OrderService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public OrderResponseDTO placeOrder(
            @AuthenticationPrincipal UserDetails user,
            @RequestBody OrderRequestDTO req
    ) {
        return orderService.placeOrder(user.getUsername(), req);
    }

    // TODO: @GetMapping and @PutMapping for viewing & updating status
}
