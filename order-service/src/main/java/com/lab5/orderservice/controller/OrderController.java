package com.lab5.orderservice.controller;

import com.lab5.orderservice.dto.OrderCreateRequest;
import com.lab5.orderservice.entity.Order;
import com.lab5.orderservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody OrderCreateRequest request) {
        return ResponseEntity.ok(orderService.placeOrder(request));
    }
}
