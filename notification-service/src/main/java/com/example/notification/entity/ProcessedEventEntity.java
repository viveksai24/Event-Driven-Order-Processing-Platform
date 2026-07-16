package com.example.notification.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "processed_events", uniqueConstraints = @UniqueConstraint(columnNames = "eventId"))
public class ProcessedEventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String eventId;

    public ProcessedEventEntity() {
    }

    public ProcessedEventEntity(String eventId) {
        this.eventId = eventId;
    }

    public String getEventId() {
        return eventId;
    }
}
