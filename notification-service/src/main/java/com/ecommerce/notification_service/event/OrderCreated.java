package com.ecommerce.notification_service.event;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderCreated(String eventId, long orderId, long customerId, BigDecimal total, Instant createdAt) {}
