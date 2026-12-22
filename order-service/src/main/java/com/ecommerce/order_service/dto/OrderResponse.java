package com.ecommerce.order_service.dto;

import com.ecommerce.order_service.entity.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(long id, OrderStatus status, Instant createdAt,
                            List<OrderItem> items, BigDecimal total) {}
