package com.checkout.payment.gateway.controller;


import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.checkout.payment.gateway.dto.PostPaymentRequest;
import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.dto.PostPaymentResponse;
import com.checkout.payment.gateway.model.ProcessedPayment;
import com.checkout.payment.gateway.repository.PaymentsRepository;
import java.util.UUID;
import com.fasterxml.jackson.annotation.JsonTypeInfo.As;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@SpringBootTest
@AutoConfigureMockMvc
class PaymentGatewayControllerTest {

  @Autowired
  private MockMvc mvc;
  @Autowired
  PaymentsRepository paymentsRepository;

  @Test
  void whenPaymentWithIdExistThenCorrectPaymentIsReturned() throws Exception {
    ProcessedPayment payment = new ProcessedPayment(UUID.randomUUID(), PaymentStatus.AUTHORIZED,
        "4321", 12, 2026, "USD", 10);

    paymentsRepository.add(payment);

    mvc.perform(MockMvcRequestBuilders.get("/payment/" + payment.id()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value(payment.status().getName()))
        .andExpect(jsonPath("$.card_number_last_four").value(payment.lastFourCardDigits()))
        .andExpect(jsonPath("$.expiry_month").value(payment.expiryMonth()))
        .andExpect(jsonPath("$.expiry_year").value(payment.expiryYear()))
        .andExpect(jsonPath("$.currency").value(payment.currency()))
        .andExpect(jsonPath("$.amount").value(payment.amount()));
  }

  @Test
  void whenPaymentWithIdDoesNotExistThen404IsReturned() throws Exception {
    mvc.perform(MockMvcRequestBuilders.get("/payment/" + UUID.randomUUID()))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.message").value("Payment ID was not found."));
  }

  @Test
  void whenValidPaymentIsPostedThenCorrectAuthorizedResponseIsReturned() throws Exception {
    PostPaymentResponse expectedResponse = new PostPaymentResponse(UUID.randomUUID(),
        PaymentStatus.AUTHORIZED,
        "4321", 12, 2026, "USD", 10);

    var response = mvc.perform(MockMvcRequestBuilders.post("/payment/process")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "card_number": "7777777777774321",
                  "expiry_month": 12,
                  "expiry_year": 2026,
                  "currency": "USD",
                  "amount": 10,
                  "cvv": "999"
                }
                """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.card_number_last_four").value(expectedResponse.cardNumberLastFour()))
        .andExpect(jsonPath("$.expiry_month").value(expectedResponse.expiryMonth()))
        .andExpect(jsonPath("$.expiry_year").value(expectedResponse.expiryYear()))
        .andExpect(jsonPath("$.currency").value(expectedResponse.currency()))
        .andExpect(jsonPath("$.amount").value(expectedResponse.amount()))
        .andExpect(jsonPath("$.status").value(expectedResponse.status().getName()))
        .andReturn();

    var testPaymentUuid = UUID.fromString(
        JsonPath.read(response.getResponse().getContentAsString(), "$.id"));

    var insertedEntity = paymentsRepository.get(testPaymentUuid).get();
    Assertions.assertEquals(insertedEntity.id(), testPaymentUuid);
    Assertions.assertEquals(insertedEntity.lastFourCardDigits(),
        expectedResponse.cardNumberLastFour());
    Assertions.assertEquals(insertedEntity.expiryMonth(), expectedResponse.expiryMonth());
    Assertions.assertEquals(insertedEntity.expiryYear(), expectedResponse.expiryYear());
    Assertions.assertEquals(insertedEntity.amount(), expectedResponse.amount());
    Assertions.assertEquals(insertedEntity.status(), expectedResponse.status());
    Assertions.assertEquals(insertedEntity.currency(), expectedResponse.currency());
  }

  @Test
  void whenValidPaymentIsPostedThenCorrectDeclinedResponseIsReturned() throws Exception {
    PostPaymentResponse expectedResponse = new PostPaymentResponse(UUID.randomUUID(),
        PaymentStatus.DECLINED,
        "4322", 12, 2026, "USD", 10);

    var response = mvc.perform(MockMvcRequestBuilders.post("/payment/process")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "card_number": "7777777777774322",
                  "expiry_month": 12,
                  "expiry_year": 2026,
                  "currency": "USD",
                  "amount": 10,
                  "cvv": "999"
                }
                """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.card_number_last_four").value(expectedResponse.cardNumberLastFour()))
        .andExpect(jsonPath("$.expiry_month").value(expectedResponse.expiryMonth()))
        .andExpect(jsonPath("$.expiry_year").value(expectedResponse.expiryYear()))
        .andExpect(jsonPath("$.currency").value(expectedResponse.currency()))
        .andExpect(jsonPath("$.amount").value(expectedResponse.amount()))
        .andExpect(jsonPath("$.status").value(expectedResponse.status().getName()))
        .andReturn();

    var testPaymentUuid = UUID.fromString(
        JsonPath.read(response.getResponse().getContentAsString(), "$.id"));

    var insertedEntity = paymentsRepository.get(testPaymentUuid).get();
    Assertions.assertEquals(insertedEntity.id(), testPaymentUuid);
    Assertions.assertEquals(insertedEntity.lastFourCardDigits(),
        expectedResponse.cardNumberLastFour());
    Assertions.assertEquals(insertedEntity.expiryMonth(), expectedResponse.expiryMonth());
    Assertions.assertEquals(insertedEntity.expiryYear(), expectedResponse.expiryYear());
    Assertions.assertEquals(insertedEntity.amount(), expectedResponse.amount());
    Assertions.assertEquals(insertedEntity.status(), expectedResponse.status());
    Assertions.assertEquals(insertedEntity.currency(), expectedResponse.currency());
  }

  @Test
  void whenAcquiringBankIsUnavailableThenAttemptIsSaved() throws Exception {
    mvc.perform(MockMvcRequestBuilders.post("/payment/process")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "card_number": "7777777777774320",
                  "expiry_month": 12,
                  "expiry_year": 2026,
                  "currency": "USD",
                  "amount": 10,
                  "cvv": "999"
                }
                """))
        .andExpect(status().isBadGateway())
        .andExpect(jsonPath("$.message").value("Acquiring bank service is not available."));

    Assertions.assertEquals(1, paymentsRepository.getAll().size());
    var savedAttempt = paymentsRepository.getAll().get(0);

    Assertions.assertEquals(PaymentStatus.REJECTED, savedAttempt.status());
    Assertions.assertEquals("4320", savedAttempt.lastFourCardDigits());
    Assertions.assertEquals(12, savedAttempt.expiryMonth());
    Assertions.assertEquals(2026, savedAttempt.expiryYear());
    Assertions.assertEquals("USD", savedAttempt.currency());
    Assertions.assertEquals(10, savedAttempt.amount());
  }

  @Test
  void whenInputIsInvalidThenAttemptIsSavedAnd400Returned() throws Exception {
    mvc.perform(MockMvcRequestBuilders.post("/payment/process")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "card_number": "77777",
                  "expiry_month": 12,
                  "expiry_year": 2026,
                  "currency": "USD",
                  "amount": 10,
                  "cvv": "999"
                }
                """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("Card number length invalid."));

    Assertions.assertEquals(1, paymentsRepository.getAll().size());
    var savedAttempt = paymentsRepository.getAll().get(0);

    Assertions.assertEquals(PaymentStatus.REJECTED, savedAttempt.status());
    Assertions.assertEquals("7777", savedAttempt.lastFourCardDigits());
    Assertions.assertEquals(12, savedAttempt.expiryMonth());
    Assertions.assertEquals(2026, savedAttempt.expiryYear());
    Assertions.assertEquals("USD", savedAttempt.currency());
    Assertions.assertEquals(10, savedAttempt.amount());

    mvc.perform(MockMvcRequestBuilders.post("/payment/process")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "card_number": "7777777777774321",
                  "expiry_month": 12,
                  "expiry_year": 2023,
                  "currency": "USD",
                  "amount": 10,
                  "cvv": "999"
                }
                """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("Card is expired."));
    Assertions.assertEquals(2, paymentsRepository.getAll().size());
    savedAttempt = paymentsRepository.getAll().stream()
        .filter(savedPayment -> savedPayment.expiryYear() == 2023).findFirst().get();

    Assertions.assertEquals(PaymentStatus.REJECTED, savedAttempt.status());
    Assertions.assertEquals("4321", savedAttempt.lastFourCardDigits());
    Assertions.assertEquals(12, savedAttempt.expiryMonth());
    Assertions.assertEquals(2023, savedAttempt.expiryYear());
    Assertions.assertEquals("USD", savedAttempt.currency());
    Assertions.assertEquals(10, savedAttempt.amount());
  }
}
