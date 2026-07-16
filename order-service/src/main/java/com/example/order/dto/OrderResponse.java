package com.example.order.dto;

import com.example.common.model.OrderStatus;

import java.math.BigDecimal;

public record OrderResponse(
        Long id,
        String productCode,
        Integer quantity,
        BigDecimal amount,
        OrderStatus status
) {
}
