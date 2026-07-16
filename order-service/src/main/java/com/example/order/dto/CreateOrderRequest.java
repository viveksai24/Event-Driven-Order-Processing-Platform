package com.example.order.dto;

import java.math.BigDecimal;

public record CreateOrderRequest(String customerId, String itemId, int quantity, BigDecimal amount) {
}
