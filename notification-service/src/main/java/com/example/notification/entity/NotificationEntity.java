package com.example.notification.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "notifications")
public class NotificationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long orderId;

    @Column(nullable = false)
    private String channel;

    @Column(nullable = false)
    private String message;

    @Column(nullable = false)
    private OffsetDateTime sentAt;

    @PrePersist
    public void prePersist() {
        sentAt = OffsetDateTime.now();
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
