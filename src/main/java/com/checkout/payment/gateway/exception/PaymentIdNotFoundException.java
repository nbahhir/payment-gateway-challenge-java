package com.checkout.payment.gateway.exception;

public class PaymentIdNotFoundException extends RuntimeException {

  public PaymentIdNotFoundException(String message) {
    super(message);
  }
}
