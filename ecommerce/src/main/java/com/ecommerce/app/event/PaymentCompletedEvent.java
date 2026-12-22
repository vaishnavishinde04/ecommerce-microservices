package com.ecommerce.app.event;

import com.ecommerce.app.entity.Payment;

public class PaymentCompletedEvent {
    private final Payment payment;
    private final boolean success;

    public PaymentCompletedEvent(Payment payment, boolean success) {
        this.payment = payment;
        this.success = success;
    }

    public Payment getPayment() { return payment; }
    public boolean isSuccess() { return success; }
}
