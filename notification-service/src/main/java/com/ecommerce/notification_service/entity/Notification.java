package com.ecommerce.notification_service.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class Notification {
    @Id
    private String eventId;
    private long customerId;
    private String message;
    private Instant createdAt = Instant.now();

    protected Notification() {}

    public Notification(String eventId, long customerId, String message) {
        this.eventId = eventId;
        this.customerId = customerId;
        this.message = message;
    }
}
