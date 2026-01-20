package com.checkout.payment.gateway.acquiring.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.UUID;

public record AcquiringBankResponse(
    @JsonProperty("authorization_code")
    UUID authorizationCode,
    boolean authorized) {

}

