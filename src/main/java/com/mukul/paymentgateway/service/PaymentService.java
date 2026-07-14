package com.mukul.paymentgateway.service;

import com.mukul.paymentgateway.api.PaymentDtos.*;
import com.mukul.paymentgateway.domain.*;
import com.mukul.paymentgateway.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;

@Service
public class PaymentService {
    private final PaymentRepository payments;
    private final RefundRepository refunds;

    public PaymentService(PaymentRepository payments, RefundRepository refunds) {
        this.payments = payments;
        this.refunds = refunds;
    }

    @Transactional
    public Payment create(UUID merchantId, String key, CreatePaymentRequest request) {
        return payments.findByMerchantIdAndIdempotencyKey(merchantId, key).orElseGet(() -> {
            Payment p = new Payment(merchantId, key, request.amount(), request.currency().toUpperCase(Locale.ROOT),
                    request.description(), request.paymentToken());
            // A real integration replaces this deterministic sandbox processor.
            if (request.paymentToken().startsWith("tok_fail"))
                p.fail("Payment was declined by the sandbox processor");
            else
                p.succeed();
            return payments.save(p);
        });
    }

    @Transactional(readOnly = true)
    public Payment get(UUID merchantId, UUID id) {
        return owned(merchantId, id);
    }

    @Transactional(readOnly = true)
    public List<Payment> list(UUID merchantId) {
        return payments.findAllByMerchantIdOrderByCreatedAtDesc(merchantId);
    }

    @Transactional
    public Refund refund(UUID merchantId, UUID id, RefundRequest request) {
        Payment p = owned(merchantId, id);
        if (p.getStatus() != PaymentStatus.SUCCEEDED && p.getStatus() != PaymentStatus.PARTIALLY_REFUNDED)
            throw new IllegalStateException("Only successful payments can be refunded");
        BigDecimal remaining = p.getAmount().subtract(p.getRefundedAmount());
        if (request.amount().compareTo(remaining) > 0)
            throw new IllegalArgumentException("Refund exceeds remaining payment amount");
        p.refund(request.amount());
        payments.save(p);
        return refunds.save(new Refund(id, request.amount(), request.reason()));
    }

    private Payment owned(UUID merchantId, UUID id) {
        return payments.findByIdAndMerchantId(id, merchantId)
                .orElseThrow(() -> new NoSuchElementException("Payment not found"));
    }
}
