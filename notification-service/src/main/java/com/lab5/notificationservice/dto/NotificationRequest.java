package com.lab5.notificationservice.dto;

import lombok.Data;

@Data
public class NotificationRequest {
    private Long orderId;
    private Long userId;
    private String customerEmail;
    private String message;
}
