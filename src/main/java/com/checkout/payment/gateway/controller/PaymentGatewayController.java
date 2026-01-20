package com.checkout.payment.gateway.controller;

import com.checkout.payment.gateway.dto.GetPaymentResponse;
import com.checkout.payment.gateway.dto.PostPaymentRequest;
import com.checkout.payment.gateway.dto.PostPaymentResponse;
import com.checkout.payment.gateway.model.ProcessedPayment;
import com.checkout.payment.gateway.service.PaymentGatewayService;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController("api")
public class PaymentGatewayController {

  private final PaymentGatewayService paymentGatewayService;

  public PaymentGatewayController(PaymentGatewayService paymentGatewayService) {
    this.paymentGatewayService = paymentGatewayService;
  }

  @GetMapping("/payment/{id}")
  public ResponseEntity<GetPaymentResponse> getPostPaymentEventById(@PathVariable UUID id) {
    return new ResponseEntity<>(buildGetResponse(paymentGatewayService.getPaymentById(id)), HttpStatus.OK);
  }


  @PostMapping("/payment/process")
  public ResponseEntity<PostPaymentResponse> processPayment(@RequestBody PostPaymentRequest paymentRequest) {
    return new ResponseEntity<>(buildPostResponse(paymentGatewayService.processPayment(paymentRequest)),
        HttpStatus.OK);

  }

  private PostPaymentResponse buildPostResponse(ProcessedPayment payment) {
    return new PostPaymentResponse(payment.id(), payment.status(), payment.lastFourCardDigits(),
        payment.expiryMonth(), payment.expiryYear(), payment.currency(), payment.amount());
  }

  private GetPaymentResponse buildGetResponse(ProcessedPayment payment) {
    return new GetPaymentResponse(payment.id(), payment.status(), payment.lastFourCardDigits(),
        payment.expiryMonth(), payment.expiryYear(), payment.currency(), payment.amount());
  }
}
