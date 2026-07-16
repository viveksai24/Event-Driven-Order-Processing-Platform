package com.example.events;

public record PaymentProcessedEvent(
        String eventId,
        String orderId,
        String paymentReference,
        boolean success) {
}
