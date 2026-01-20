package com.checkout.payment.gateway.acquiring.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AcquiringBankRequest(

    @JsonProperty("card_number")
    String cardNumber,
    @JsonProperty("expiry_date")
    String expiryDate,
    String currency,
    int amount,
    String cvv) {

}
