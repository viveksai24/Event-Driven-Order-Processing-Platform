package com.example.events;

import java.math.BigDecimal;

public record OrderCreatedEvent(
        String eventId,
        String orderId,
        String customerId,
        String itemId,
        int quantity,
        BigDecimal amount) {
}
