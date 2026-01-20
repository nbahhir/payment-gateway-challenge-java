package com.checkout.payment.gateway.service;

import com.checkout.payment.gateway.acquiring.client.AcquiringBankClient;
import com.checkout.payment.gateway.acquiring.dto.AcquiringBankRequest;
import com.checkout.payment.gateway.acquiring.dto.AcquiringBankResponse;
import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.exception.AcquiringBankNotAvailable;
import com.checkout.payment.gateway.exception.EventProcessingException;
import com.checkout.payment.gateway.dto.PostPaymentRequest;
import com.checkout.payment.gateway.dto.PostPaymentResponse;
import com.checkout.payment.gateway.exception.PaymentIdNotFoundException;
import com.checkout.payment.gateway.model.ProcessedPayment;
import com.checkout.payment.gateway.repository.PaymentsRepository;
import java.time.YearMonth;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PaymentGatewayService {

  private static final Logger LOG = LoggerFactory.getLogger(PaymentGatewayService.class);

  private static final List<String> SUPPORTED_CURRENCIES = List.of("USD", "EUR", "GBP");
  private static final String CARD_NUMBER_PLACEHOLDER = "XXXX";

  private final PaymentsRepository paymentsRepository;
  private final AcquiringBankClient acquiringBankClient;

  public PaymentGatewayService(PaymentsRepository paymentsRepository,
      AcquiringBankClient acquiringBankClient) {
    this.paymentsRepository = paymentsRepository;
    this.acquiringBankClient = acquiringBankClient;
  }

  public ProcessedPayment getPaymentById(UUID id) {
    LOG.debug("Requesting access to to payment with ID {}", id);
    return paymentsRepository.get(id)
        .orElseThrow(() -> new PaymentIdNotFoundException("Invalid ID"));
  }

  public ProcessedPayment processPayment(PostPaymentRequest paymentRequest) {
    var currentPaymentId = UUID.randomUUID();
    try {
      validatePaymentInformation(paymentRequest);
    } catch (EventProcessingException ex) {
      var processedPayment = buildProcessedPayment(currentPaymentId, PaymentStatus.REJECTED,
          paymentRequest);
      paymentsRepository.add(processedPayment);
      throw ex;
    }

    try {
      var bankResponse = acquiringBankClient.authorizePayment(
          buildAcquiringRequest(paymentRequest));
      var paymentStatus =
          bankResponse.authorized() ? PaymentStatus.AUTHORIZED : PaymentStatus.DECLINED;
      var processedPayment = buildProcessedPayment(currentPaymentId, paymentStatus, paymentRequest);
      paymentsRepository.add(processedPayment);
      return processedPayment;
    } catch (AcquiringBankNotAvailable ex) {
      var processedPayment = buildProcessedPayment(currentPaymentId, PaymentStatus.REJECTED,
          paymentRequest);
      paymentsRepository.add(processedPayment);
      throw ex;
    }
  }

  private void validatePaymentInformation(PostPaymentRequest request) {
    // Null checks
    if (request.cardNumber() == null || request.cardNumber().isEmpty()) {
      throw new EventProcessingException("Card number cannot be null.");
    }

    if (request.currency() == null || request.currency().isEmpty()) {
      throw new EventProcessingException("Currency cannot be null.");
    }

    if (request.cvv() == null || request.cvv().isEmpty()) {
      throw new EventProcessingException("CVV cannot be null.");
    }

    // Card number related checks
    var cardNumber = request.cardNumber().trim();
    if (cardNumber.length() < 14 || cardNumber.length() > 19) {
      throw new EventProcessingException("Card number length invalid.");
    }
    if (!cardNumber.matches("\\d+")) {
      throw new EventProcessingException("Card number contains non-numeric characters.");
    }

    // Month and year related checks
    if (request.expiryMonth() < 1 || request.expiryMonth() > 12) {
      throw new EventProcessingException("Expiry month should be valid and between 1 and 12.");
    }

    var currentYearAndMonth = YearMonth.now();
    var expYearAndMonth = YearMonth.of(request.expiryYear(), request.expiryMonth());

    if (expYearAndMonth.isBefore(currentYearAndMonth)) {
      throw new EventProcessingException("Card is expired.");
    }

    // Currency related check
    if (!SUPPORTED_CURRENCIES.contains(request.currency().trim().toUpperCase())) {
      throw new EventProcessingException("Currency is not supported.");
    }

    // CVV related checks
    var cvv = request.cvv().trim();
    if (cvv.length() < 1 || cvv.length() > 3) {
      throw new EventProcessingException("CVV length is invalid.");
    }
    if (!cvv.matches("\\d+")) {
      throw new EventProcessingException("CVV contains non-numeric characters.");
    }

    // Amount related check
    if (request.amount() <= 1) {
      throw new EventProcessingException("Amount cannot be less than 1.");
    }
  }

  private AcquiringBankRequest buildAcquiringRequest(PostPaymentRequest paymentRequest) {
    var expiryDate = String.format("%d/%d", paymentRequest.expiryMonth(),
        paymentRequest.expiryYear());
    return new AcquiringBankRequest(paymentRequest.cardNumber(), expiryDate,
        paymentRequest.currency(),
        paymentRequest.amount(), paymentRequest.cvv());
  }

  private ProcessedPayment buildProcessedPayment(UUID uuid, PaymentStatus status,
      PostPaymentRequest req) {
    return new ProcessedPayment(uuid, status,
        extractFourLastDigits(req.cardNumber()), req.expiryMonth(),
        req.expiryYear(), req.currency(), req.amount());
  }

  private String extractFourLastDigits(String cardNumber) {
    if (cardNumber == null || cardNumber.length() < 4 || !cardNumber.matches("\\d+")) {
      return CARD_NUMBER_PLACEHOLDER;
    }
    return cardNumber.substring(cardNumber.length() - 4);
  }

}
