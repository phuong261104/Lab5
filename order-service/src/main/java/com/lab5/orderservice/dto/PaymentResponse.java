package com.lab5.orderservice.dto;

import lombok.Data;

@Data
public class PaymentResponse {
    private Long id;
    private Long orderId;
    private String paymentMethod;
    private Double amount;
    private String status;
}
