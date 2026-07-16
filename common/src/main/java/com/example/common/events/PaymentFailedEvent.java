package com.example.common.events;

public record PaymentFailedEvent(
        String eventId,
        Long orderId,
        String reason
) {
}
