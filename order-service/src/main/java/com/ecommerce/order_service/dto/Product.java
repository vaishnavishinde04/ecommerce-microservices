package com.ecommerce.order_service.dto;

import java.math.BigDecimal;

public record Product(long id, String name, BigDecimal price) {}
