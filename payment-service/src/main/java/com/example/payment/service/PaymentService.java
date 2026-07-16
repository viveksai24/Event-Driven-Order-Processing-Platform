package com.example.payment.service;

import com.example.payment.entity.PaymentEntity;
import com.example.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public boolean processPayment(Long orderId, BigDecimal amount) {
        PaymentEntity payment = new PaymentEntity();
        payment.setOrderId(orderId);
        payment.setAmount(amount);

        boolean success = amount.signum() > 0;
        payment.setStatus(success ? "COMPLETED" : "FAILED");
        paymentRepository.save(payment);

        return success;
    }
}
