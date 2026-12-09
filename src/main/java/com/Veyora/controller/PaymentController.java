
package com.Veyora.controller;

import com.Veyora.dto.OrderResponse;
import com.Veyora.dto.PaymentAdminResponse;
import com.Veyora.dto.PaymentOrderResponse;
import com.Veyora.dto.PaymentReconciliationRequest;
import com.Veyora.dto.PaymentRecoveryRequest;
import com.Veyora.dto.PaymentVerificationRequest;

import com.Veyora.service.PaymentService;
import com.Veyora.service.PaymentRecoveryService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final PaymentRecoveryService paymentRecoveryService;

    public PaymentController(
        PaymentService paymentService,
        PaymentRecoveryService paymentRecoveryService) {

        this.paymentService = paymentService;
        this.paymentRecoveryService = paymentRecoveryService;
    }

    @PostMapping("/create-order")
    public ResponseEntity<PaymentOrderResponse> createPaymentOrder(
        Authentication authentication) {

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(paymentService.createPaymentOrder(authentication.getName()));
    }

    @PostMapping("/verify")
    public ResponseEntity<OrderResponse> verifyPayment(
        @Valid @RequestBody PaymentVerificationRequest request,
        Authentication authentication) {

        return ResponseEntity.ok(
            paymentService.verifyPayment(authentication.getName(), request));
    }

    @GetMapping("/admin/reconciliation-pending")
    public ResponseEntity<List<PaymentAdminResponse>> getPendingReconciliationPayments() {

        return ResponseEntity.ok(
            paymentService.getPendingReconciliationPayments());
    }

    @PostMapping("/admin/{paymentAttemptId}/reconcile")
    public ResponseEntity<PaymentAdminResponse> reconcileCapturedPayment(
        @PathVariable Long paymentAttemptId,
        @Valid @RequestBody PaymentReconciliationRequest request) {

        return ResponseEntity.ok(
            paymentService.reconcileCapturedPayment(paymentAttemptId, request));
    }

    @GetMapping("/admin/refund-required")
    public ResponseEntity<List<PaymentAdminResponse>> getRefundRequiredPayments() {

        return ResponseEntity.ok(
            paymentService.getRefundRequiredPayments());
    }

    @PostMapping("/admin/{paymentAttemptId}/refund")
    public ResponseEntity<PaymentAdminResponse> refundPayment(
        @PathVariable Long paymentAttemptId) {

        return ResponseEntity.ok(
            paymentService.refundPayment(paymentAttemptId));
    }

    // Recover an already captured Razorpay payment.
    // Accessible only to ADMIN through SecurityConfig.
    @PostMapping("/admin/{paymentAttemptId}/recover")
    public ResponseEntity<PaymentAdminResponse> recoverCapturedPayment(
        @PathVariable Long paymentAttemptId,
        @Valid @RequestBody PaymentRecoveryRequest request) {

        return ResponseEntity.ok(
            paymentRecoveryService.recoverCapturedPayment(
                paymentAttemptId, request));
    }
}
