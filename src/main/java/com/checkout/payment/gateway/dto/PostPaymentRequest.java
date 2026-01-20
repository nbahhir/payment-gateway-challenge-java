package com.checkout.payment.gateway.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;

public record PostPaymentRequest(
    @JsonProperty("card_number")
    String cardNumber,
    @JsonProperty("expiry_month")
    int expiryMonth,
    @JsonProperty("expiry_year")
    int expiryYear,
    String currency,
    int amount,
    String cvv) {

}
