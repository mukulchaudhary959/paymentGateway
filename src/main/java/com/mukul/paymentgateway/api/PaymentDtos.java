package com.mukul.paymentgateway.api;

import com.mukul.paymentgateway.domain.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class PaymentDtos {
    private PaymentDtos() {
    }

    public record CreatePaymentRequest(
            @NotNull @DecimalMin("0.01") @Digits(integer = 17, fraction = 2) BigDecimal amount,
            @NotBlank @Pattern(regexp = "[A-Za-z]{3}") String currency, @NotBlank @Size(max = 500) String description,
            @NotBlank @Size(max = 100) String paymentToken) {
    }

    public record RefundRequest(@NotNull @DecimalMin("0.01") @Digits(integer = 17, fraction = 2) BigDecimal amount,
            @NotBlank @Size(max = 500) String reason) {
    }

    public record PaymentResponse(UUID id, BigDecimal amount, String currency, String description,
            BigDecimal refundedAmount,
            PaymentStatus status, String failureReason, Instant createdAt, Instant updatedAt) {
        public static PaymentResponse from(Payment p) {
            return new PaymentResponse(p.getId(), p.getAmount(), p.getCurrency(), p.getDescription(),
                    p.getRefundedAmount(), p.getStatus(), p.getFailureReason(), p.getCreatedAt(), p.getUpdatedAt());
        }
    }

    public record RefundResponse(UUID id, UUID paymentId, BigDecimal amount, String reason, Instant createdAt) {
        public static RefundResponse from(Refund r) {
            return new RefundResponse(r.getId(), r.getPaymentId(), r.getAmount(), r.getReason(), r.getCreatedAt());
        }
    }
}
