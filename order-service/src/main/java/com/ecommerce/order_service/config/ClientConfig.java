package com.ecommerce.order_service.config;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;

@Configuration
public class ClientConfig {
    @Bean
    RequestInterceptor checkoutKey(@Value("${checkout.secret}") String secret) {
        if (secret.length() < 32) throw new IllegalArgumentException("CHECKOUT_SECRET needs 32 characters");
        return request -> request.header("X-Checkout-Key", secret);
    }
}
