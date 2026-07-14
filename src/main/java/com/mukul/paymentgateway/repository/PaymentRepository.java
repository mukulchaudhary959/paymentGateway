package com.mukul.paymentgateway.repository;

import com.mukul.paymentgateway.domain.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    Optional<Payment> findByMerchantIdAndIdempotencyKey(UUID merchantId, String key);

    Optional<Payment> findByIdAndMerchantId(UUID id, UUID merchantId);

    List<Payment> findAllByMerchantIdOrderByCreatedAtDesc(UUID merchantId);
}
