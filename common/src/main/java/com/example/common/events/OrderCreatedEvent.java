package com.example.common.events;

import java.math.BigDecimal;

public record OrderCreatedEvent(
        String eventId,
        Long orderId,
        String productCode,
        Integer quantity,
        BigDecimal amount
) {
}
