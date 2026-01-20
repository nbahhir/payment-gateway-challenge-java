package com.checkout.payment.gateway.exception;

public class AcquiringBankNotAvailable extends RuntimeException {

  public AcquiringBankNotAvailable(String message) {
    super(message);
  }
}
