package com.example.common.events;

public record InventoryFailedEvent(
        String eventId,
        Long orderId,
        String reason
) {
}
