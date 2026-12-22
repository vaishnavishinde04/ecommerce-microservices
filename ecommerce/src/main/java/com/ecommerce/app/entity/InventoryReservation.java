package com.ecommerce.app.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
class InventoryReservation {

    @Id
    private Long id;

    private Long productId;

    private Long orderId;

    private Integer quantity;

    private ReservationStatus status;

    private LocalDateTime expiresAt;
}
