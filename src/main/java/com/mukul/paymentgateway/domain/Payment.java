package com.mukul.paymentgateway.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payments", uniqueConstraints = @UniqueConstraint(columnNames = { "merchant_id", "idempotency_key" }))
public class Payment {
    @Id
    private UUID id;
    @Column(name = "merchant_id", nullable = false)
    private UUID merchantId;
    @Column(name = "idempotency_key", nullable = false, length = 100)
    private String idempotencyKey;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false, length = 3)
    private String currency;
    @Column(nullable = false, length = 500)
    private String description;
    @Column(name = "payment_token", nullable = false, length = 100)
    private String paymentToken;
    @Column(name = "refunded_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal refundedAmount;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PaymentStatus status;
    @Column(name = "failure_reason", length = 255)
    private String failureReason;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Payment() {
    }

    public Payment(UUID merchantId, String key, BigDecimal amount, String currency, String description, String token) {
        this.id = UUID.randomUUID();
        this.merchantId = merchantId;
        this.idempotencyKey = key;
        this.amount = amount;
        this.currency = currency;
        this.description = description;
        this.paymentToken = token;
        this.refundedAmount = BigDecimal.ZERO;
        this.status = PaymentStatus.PENDING;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public void succeed() {
        status = PaymentStatus.SUCCEEDED;
        updatedAt = Instant.now();
    }

    public void fail(String reason) {
        status = PaymentStatus.FAILED;
        failureReason = reason;
        updatedAt = Instant.now();
    }

    public void refund(BigDecimal value) {
        refundedAmount = refundedAmount.add(value);
        status = refundedAmount.compareTo(amount) == 0 ? PaymentStatus.REFUNDED : PaymentStatus.PARTIALLY_REFUNDED;
        updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getMerchantId() {
        return merchantId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getRefundedAmount() {
        return refundedAmount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
