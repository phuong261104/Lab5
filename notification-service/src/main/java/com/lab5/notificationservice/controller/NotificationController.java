package com.lab5.notificationservice.controller;

import com.lab5.notificationservice.dto.NotificationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private static final Logger logger = LoggerFactory.getLogger(NotificationController.class);

    @PostMapping
    public ResponseEntity<String> sendNotification(@RequestBody NotificationRequest request) {
        logger.info("=========================================");
        logger.info("NOTIFICATION RECEIVED:");
        logger.info("Order ID: {}", request.getOrderId());
        logger.info("User ID: {}", request.getUserId());
        logger.info("Customer Email: {}", request.getCustomerEmail());
        logger.info("Message: {}", request.getMessage());
        logger.info("=========================================");
        return ResponseEntity.ok("Notification processed");
    }
}
