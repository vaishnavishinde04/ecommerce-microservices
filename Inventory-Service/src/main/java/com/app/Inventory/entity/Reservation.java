package com.app.Inventory.entity;

import jakarta.persistence.*;
import java.util.*;

@Entity
public class Reservation {
    @Id
    private Long orderId;
    @ElementCollection
    @MapKeyColumn(name = "product_id")
    @Column(name = "quantity")
    private Map<Long, Integer> quantities = new HashMap<>();
    private boolean released;

    protected Reservation() {}

    public Reservation(Long orderId, Map<Long, Integer> quantities) {
        this.orderId = orderId;
        this.quantities.putAll(quantities);
    }

    public Map<Long, Integer> quantities() { return Collections.unmodifiableMap(quantities); }
    public boolean isReleased() { return released; }
    public void release() { released = true; }
}
