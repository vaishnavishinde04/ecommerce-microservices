package com.app.Inventory.dto;

import jakarta.validation.constraints.Positive;

public record StockItem(@Positive long productId, @Positive int quantity) {}
