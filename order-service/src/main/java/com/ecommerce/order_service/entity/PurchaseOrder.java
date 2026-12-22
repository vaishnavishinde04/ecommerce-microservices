package com.ecommerce.order_service.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Entity
@Table(name = "orders", uniqueConstraints = @UniqueConstraint(columnNames = {"customer_id", "request_key"}))
public class PurchaseOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "customer_id", nullable = false)
    private long customerId;
    @Column(name = "request_key", nullable = false, length = 64)
    private String requestKey;
    private long cartId;
    private long revision;
    private Instant createdAt = Instant.now();
    @Enumerated(EnumType.STRING)
    private OrderStatus status = OrderStatus.PENDING;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_items", joinColumns = @JoinColumn(name = "order_id"))
    private List<OrderItem> items = new ArrayList<>();
    private boolean eventPending;

    protected PurchaseOrder() {}

    public PurchaseOrder(long customerId, String key, long cartId, long revision, List<OrderItem> items) {
        this.customerId = customerId;
        this.requestKey = key;
        this.cartId = cartId;
        this.revision = revision;
        this.items.addAll(items);
    }

    public Long id() { return id; }
    public long customerId() { return customerId; }
    public long cartId() { return cartId; }
    public long revision() { return revision; }
    public Instant createdAt() { return createdAt; }
    public OrderStatus status() { return status; }
    public List<OrderItem> items() { return List.copyOf(items); }

    public BigDecimal total() {
        return items.stream().map(OrderItem::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void placed() {
        status = OrderStatus.PLACED;
        eventPending = true;
    }

    public void reject() { status = OrderStatus.REJECTED; }
    public void releaseStock() { status = OrderStatus.RELEASING; }
    public void cancel() { status = OrderStatus.CANCELLING; }
    public void cancelled() { status = OrderStatus.CANCELLED; }
}
