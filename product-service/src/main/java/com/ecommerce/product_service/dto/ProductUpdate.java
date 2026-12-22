package com.ecommerce.product_service.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductUpdate(@NotBlank @Size(max = 255) String name, @Size(max = 255) String description,
                            @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal price,
                            @NotNull @Positive Long categoryId) {}
