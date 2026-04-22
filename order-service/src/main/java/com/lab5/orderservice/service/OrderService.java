package com.lab5.orderservice.service;

import com.lab5.orderservice.dto.NotificationRequest;
import com.lab5.orderservice.dto.OrderCreateRequest;
import com.lab5.orderservice.dto.PaymentRequest;
import com.lab5.orderservice.dto.PaymentResponse;
import com.lab5.orderservice.entity.Order;
import com.lab5.orderservice.entity.OrderItem;
import com.lab5.orderservice.feign.NotificationClient;
import com.lab5.orderservice.feign.PaymentClient;
import com.lab5.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final PaymentClient paymentClient;
    private final NotificationClient notificationClient;

    @Transactional
    public Order placeOrder(OrderCreateRequest request) {
        Order order = new Order();
        order.setUserId(request.getUserId());
        order.setCustomerEmail(request.getCustomerEmail());
        order.setStatus("PENDING");

        double totalAmount = 0.0;
        for (OrderCreateRequest.OrderItemDto itemDto : request.getItems()) {
            OrderItem item = new OrderItem();
            item.setFoodId(itemDto.getFoodId());
            item.setQuantity(itemDto.getQuantity());
            item.setPrice(itemDto.getPrice());
            item.setOrder(order);
            order.getItems().add(item);

            totalAmount += item.getPrice() * item.getQuantity();
        }
        order.setTotalAmount(totalAmount);
        
        // Save initial order
        order = orderRepository.save(order);

        // Call Payment Service
        PaymentRequest paymentRequest = new PaymentRequest();
        paymentRequest.setOrderId(order.getId());
        paymentRequest.setAmount(totalAmount);
        paymentRequest.setPaymentMethod(request.getPaymentMethod());

        PaymentResponse paymentResponse = null;
        try {
            paymentResponse = paymentClient.processPayment(paymentRequest);
        } catch (Exception e) {
             order.setStatus("FAILED");
             orderRepository.save(order);
             throw new RuntimeException("Payment service is unavailable");
        }

        if (paymentResponse != null && "SUCCESS".equals(paymentResponse.getStatus())) {
            order.setStatus("COMPLETED");
            orderRepository.save(order);

            // Call Notification Service
            try {
                NotificationRequest notificationRequest = new NotificationRequest(
                        order.getId(),
                        order.getUserId(),
                        order.getCustomerEmail(),
                        "Your order has been successfully placed and paid using " + request.getPaymentMethod()
                );
                notificationClient.sendNotification(notificationRequest);
            } catch (Exception e) {
                // Log failure to send notification but don't fail the order
                System.err.println("Failed to send notification for order: " + order.getId());
            }

        } else {
            order.setStatus("FAILED");
            orderRepository.save(order);
            throw new RuntimeException("Payment failed");
        }

        return order;
    }
}
