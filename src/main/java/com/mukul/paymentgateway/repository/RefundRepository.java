package com.mukul.paymentgateway.repository;

import com.mukul.paymentgateway.domain.Refund;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface RefundRepository extends JpaRepository<Refund, UUID> {
}
