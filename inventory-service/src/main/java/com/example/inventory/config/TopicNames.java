package com.example.inventory.config;

public final class TopicNames {
    private TopicNames() {
    }

    public static final String ORDER_CREATED = "order.created";
    public static final String INVENTORY_RESERVED = "inventory.reserved";
    public static final String INVENTORY_FAILED = "inventory.failed";
}
