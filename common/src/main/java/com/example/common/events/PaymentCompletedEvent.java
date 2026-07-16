package com.example.common.events;

import java.math.BigDecimal;

public record PaymentCompletedEvent(
        String eventId,
        Long orderId,
        BigDecimal amount
) {
}
