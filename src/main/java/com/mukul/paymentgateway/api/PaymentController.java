package com.mukul.paymentgateway.api;

import com.mukul.paymentgateway.api.PaymentDtos.*;
import com.mukul.paymentgateway.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {
    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> create(@RequestAttribute UUID merchantId,
            @RequestHeader("Idempotency-Key") String key, @Valid @RequestBody CreatePaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(PaymentResponse.from(service.create(merchantId, key, request)));
    }

    @GetMapping("/{id}")
    public PaymentResponse get(@RequestAttribute UUID merchantId, @PathVariable UUID id) {
        return PaymentResponse.from(service.get(merchantId, id));
    }

    @GetMapping
    public List<PaymentResponse> list(@RequestAttribute UUID merchantId) {
        return service.list(merchantId).stream().map(PaymentResponse::from).toList();
    }

    @PostMapping("/{id}/refunds")
    public ResponseEntity<RefundResponse> refund(@RequestAttribute UUID merchantId, @PathVariable UUID id,
            @Valid @RequestBody RefundRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(RefundResponse.from(service.refund(merchantId, id, request)));
    }
}
