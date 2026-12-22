package com.ecommerce.customer_service.dto;

import jakarta.validation.constraints.*;
import java.util.Locale;

public record Credentials(@NotBlank @Email @Size(max = 254) String email,
                          @NotBlank @Size(min = 8, max = 72) String password) {
    public Credentials {
        if (email != null) email = email.strip().toLowerCase(Locale.ROOT);
    }
}
