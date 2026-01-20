package com.checkout.payment.gateway.repository;

import com.checkout.payment.gateway.dto.PostPaymentResponse;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.model.ProcessedPayment;
import org.springframework.stereotype.Repository;

@Repository
public class PaymentsRepository {

  private final HashMap<UUID, ProcessedPayment> payments = new HashMap<>();

  public void add(ProcessedPayment payment) {
    payments.put(payment.id(), payment);
  }

  public Optional<ProcessedPayment> get(UUID id) {
    return Optional.ofNullable(payments.get(id));
  }

  public List<ProcessedPayment> getAll() {
    return payments.values().stream().toList();
  }

}
