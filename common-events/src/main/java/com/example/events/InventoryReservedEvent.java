package com.example.events;

import java.math.BigDecimal;

public record InventoryReservedEvent(
        String eventId,
        String orderId,
        String itemId,
        int quantity,
        BigDecimal amount) {
}
