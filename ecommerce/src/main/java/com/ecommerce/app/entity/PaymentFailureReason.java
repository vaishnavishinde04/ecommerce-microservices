package com.ecommerce.app.entity;

public enum PaymentFailureReason {
    NONE,
    INSUFFICIENT_FUNDS,
    EXPIRED_CARD,
    INVALID_CVV,
    UNKNOWN
}