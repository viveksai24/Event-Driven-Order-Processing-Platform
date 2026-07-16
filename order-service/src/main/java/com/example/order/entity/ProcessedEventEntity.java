package com.example.order.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "processed_events", uniqueConstraints = @UniqueConstraint(columnNames = "eventId"))
public class ProcessedEventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String eventId;

    @Column(nullable = false)
    private OffsetDateTime processedAt;

    @PrePersist
    public void prePersist() {
        processedAt = OffsetDateTime.now();
    }

    public ProcessedEventEntity() {
    }

    public ProcessedEventEntity(String eventId) {
        this.eventId = eventId;
    }

    public String getEventId() {
        return eventId;
    }
}
