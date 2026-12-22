package com.ecommerce.app.service;

import org.springframework.stereotype.Component;
import com.ecommerce.app.entity.PaymentFailureReason;
import com.ecommerce.app.entity.PaymentMethod;

@Component
public class FakePaymentGateway {

    private static final String SUCCESS_CARD = "4111111111111111";
    private static final String INSUFFICIENT_FUNDS_CARD = "4000000000000002";
    private static final String EXPIRED_CARD = "4000000000000069";
    private static final String INVALID_CVV_CARD = "4000000000000127";

    public PaymentResult process(PaymentMethod method,
                                  String cardNumber,
                                  String upiId) {
        switch (method) {
            case CREDIT_CARD:
            case DEBIT_CARD:
                return processCard(cardNumber);
            case UPI:
                return processUPI(upiId);
            case NET_BANKING:
                return processNetBanking();
            default:
                return PaymentResult.failure(
                    PaymentFailureReason.UNKNOWN,
                    "Unknown payment method");
        }
    }

    private PaymentResult processCard(String cardNumber) {
        if (cardNumber == null || cardNumber.isBlank()) {
            return PaymentResult.failure(
                PaymentFailureReason.UNKNOWN,
                "Card number is required");
        }

        String cleanCard = cardNumber.replaceAll("\\s+", "");

        switch (cleanCard) {
            case SUCCESS_CARD:
                return PaymentResult.success("Payment successful");

            case INSUFFICIENT_FUNDS_CARD:
                return PaymentResult.failure(
                    PaymentFailureReason.INSUFFICIENT_FUNDS,
                    "Your card has insufficient funds");

            case EXPIRED_CARD:
                return PaymentResult.failure(
                    PaymentFailureReason.EXPIRED_CARD,
                    "Your card has expired");

            case INVALID_CVV_CARD:
                return PaymentResult.failure(
                    PaymentFailureReason.INVALID_CVV,
                    "Invalid CVV");

            default:
                return PaymentResult.failure(
                    PaymentFailureReason.UNKNOWN,
                    "Card declined. Use test card numbers.");
        }
    }

    private PaymentResult processUPI(String upiId) {
        if (upiId == null || upiId.isBlank()) {
            return PaymentResult.failure(
                PaymentFailureReason.UNKNOWN,
                "UPI id is required");
        }
        if (upiId.contains("@")) {
            return PaymentResult.success("UPI payment successful");
        }
        return PaymentResult.failure(
            PaymentFailureReason.UNKNOWN,
            "Invalid UPI id format");
    }

    private PaymentResult processNetBanking() {
        return PaymentResult.success("Net banking payment successful");
    }

    public static class PaymentResult {
        private final boolean success;
        private final PaymentFailureReason failureReason;
        private final String message;

        private PaymentResult(boolean success,
                              PaymentFailureReason failureReason,
                              String message) {
            this.success = success;
            this.failureReason = failureReason;
            this.message = message;
        }

        public static PaymentResult success(String message) {
            return new PaymentResult(true, PaymentFailureReason.NONE, message);
        }

        public static PaymentResult failure(PaymentFailureReason reason,
                                            String message) {
            return new PaymentResult(false, reason, message);
        }

        public boolean isSuccess() { return success; }
        public PaymentFailureReason getFailureReason() { return failureReason; }
        public String getMessage() { return message; }
    }
}