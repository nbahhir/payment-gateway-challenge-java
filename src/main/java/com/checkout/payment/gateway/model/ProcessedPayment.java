package com.checkout.payment.gateway.model;

import com.checkout.payment.gateway.enums.PaymentStatus;
import java.util.UUID;

public record ProcessedPayment(
    UUID id,
    PaymentStatus status,
    String lastFourCardDigits,
    int expiryMonth,
    int expiryYear,
    String currency,
    int amount
) {

}
