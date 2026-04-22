package com.lab5.orderservice.dto;

import lombok.Data;
import java.util.List;

@Data
public class OrderCreateRequest {
    private Long userId;
    private String customerEmail;
    private String paymentMethod;
    private List<OrderItemDto> items;

    @Data
    public static class OrderItemDto {
        private Long foodId;
        private Integer quantity;
        private Double price;
    }
}
