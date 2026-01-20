package com.checkout.payment.gateway.acquiring.client;

import com.checkout.payment.gateway.acquiring.dto.AcquiringBankRequest;
import com.checkout.payment.gateway.acquiring.dto.AcquiringBankResponse;
import com.checkout.payment.gateway.exception.AcquiringBankNotAvailable;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

public class AcquiringBankClient {

  private final AcquiringClientProperties properties;
  private final RestTemplate restTemplate;

  public AcquiringBankClient(AcquiringClientProperties properties, RestTemplate restTemplate) {
    this.properties = properties;
    this.restTemplate = restTemplate;
  }

  public AcquiringBankResponse authorizePayment(AcquiringBankRequest request) {
    try {
      var responseEntity = restTemplate.postForEntity(properties.getUrl() + "/payments", request,
          AcquiringBankResponse.class);
      return responseEntity.getBody();
    } catch (HttpStatusCodeException ex) {
      throw new AcquiringBankNotAvailable("Acquiring Bank service is not available.");
    }
  }

}
