package com.ecommerce.order_service.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Embeddable
public record OrderItem(long productId, String name, int quantity,
                        @Column(precision = 12, scale = 2) BigDecimal unitPrice) {
    public BigDecimal subtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
