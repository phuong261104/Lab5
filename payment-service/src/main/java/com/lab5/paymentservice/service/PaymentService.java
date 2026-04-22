package com.lab5.paymentservice.service;

import com.lab5.paymentservice.entity.Payment;
import com.lab5.paymentservice.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public Payment processPayment(Payment payment) {
        // Simulate payment processing
        boolean isSuccess = new Random().nextBoolean(); 
        
        payment.setStatus(isSuccess ? "SUCCESS" : "FAILED");
        if("COD".equalsIgnoreCase(payment.getPaymentMethod())) {
             payment.setStatus("SUCCESS"); // COD always success for simple setup
        }
        
        return paymentRepository.save(payment);
    }
}
