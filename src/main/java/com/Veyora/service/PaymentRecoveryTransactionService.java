
package com.Veyora.service;

import com.Veyora.dto.PaymentAdminResponse;
import com.Veyora.dto.OrderResponse;
import com.Veyora.entity.PaymentAttempt;
import com.Veyora.entity.PaymentAttemptStatus;
import com.Veyora.exception.PaymentReconciliationException;
import com.Veyora.exception.ResourceNotFoundException;
import com.Veyora.repository.PaymentAttemptRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class PaymentRecoveryTransactionService {

    private final PaymentAttemptRepository paymentAttemptRepository;
    private final OrderService orderService;

    public PaymentRecoveryTransactionService(
        PaymentAttemptRepository paymentAttemptRepository,
        OrderService orderService) {

        this.paymentAttemptRepository = paymentAttemptRepository;
        this.orderService = orderService;
    }

    /**
     * Creates the missing Veyora order and links the captured payment.
     * Order creation, stock changes and payment update share one transaction.
     */
    @Transactional
    public PaymentAdminResponse completeRecovery(
        Long paymentAttemptId,
        String razorpayPaymentId) {

        PaymentAttempt attempt =
            paymentAttemptRepository.findByIdForUpdate(paymentAttemptId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Payment attempt not found"));

        // Make recovery idempotent.
        if (attempt.getStatus() == PaymentAttemptStatus.PAID
            && razorpayPaymentId.equals(attempt.getRazorpayPaymentId())
            && attempt.getLocalOrderId() != null) {

            return toAdminResponse(attempt);
        }

        if (attempt.getStatus() != PaymentAttemptStatus.CREATED
            || attempt.getLocalOrderId() != null) {

            throw new PaymentReconciliationException(
                "Only an unlinked CREATED payment attempt can be recovered. " +
                    "Current status: " + attempt.getStatus());
        }

        if (!"INR".equalsIgnoreCase(attempt.getCurrency())) {
            throw new PaymentReconciliationException(
                "Only INR payment attempts can be recovered by this operation");
        }

        PaymentAttempt alreadyUsed =
            paymentAttemptRepository
                .findByRazorpayPaymentId(razorpayPaymentId)
                .orElse(null);

        if (alreadyUsed != null
            && !alreadyUsed.getId().equals(attempt.getId())) {

            throw new PaymentReconciliationException(
                "This Razorpay payment ID is already linked to another payment attempt");
        }

        try {
            BigDecimal expectedAmount =
                BigDecimal.valueOf(attempt.getAmountPaise(), 2);

            // Existing OrderService validates cart amount and stock.
            OrderResponse order = orderService.checkout(
                attempt.getUser().getEmail(),
                expectedAmount
            );

            attempt.setRazorpayPaymentId(razorpayPaymentId);
            attempt.setLocalOrderId(order.orderId());
            attempt.setStatus(PaymentAttemptStatus.PAID);

            PaymentAttempt saved =
                paymentAttemptRepository.saveAndFlush(attempt);

            return toAdminResponse(saved);

        } catch (RuntimeException exception) {

            // The transaction must roll back. The coordinator will
            // separately mark the captured payment REFUND_REQUIRED.
            throw new CheckoutRecoveryException(
                "Captured payment could not be converted into a Veyora order",
                exception
            );
        }
    }

    /**
     * Runs in a separate transaction after checkout has rolled back.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public PaymentAdminResponse markRefundRequired(
        Long paymentAttemptId,
        String razorpayPaymentId) {

        PaymentAttempt attempt =
            paymentAttemptRepository.findByIdForUpdate(paymentAttemptId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Payment attempt not found"));

        if (attempt.getStatus() == PaymentAttemptStatus.PAID) {

            if (razorpayPaymentId.equals(attempt.getRazorpayPaymentId())) {
                return toAdminResponse(attempt);
            }

            throw new PaymentReconciliationException(
                "Payment attempt is already linked to another payment");
        }

        if (attempt.getStatus() == PaymentAttemptStatus.REFUND_REQUIRED
            && razorpayPaymentId.equals(attempt.getRazorpayPaymentId())) {

            return toAdminResponse(attempt);
        }

        if (attempt.getStatus() != PaymentAttemptStatus.CREATED
            || attempt.getLocalOrderId() != null) {

            throw new PaymentReconciliationException(
                "Payment attempt cannot be marked for refund in its current state");
        }

        PaymentAttempt alreadyUsed =
            paymentAttemptRepository
                .findByRazorpayPaymentId(razorpayPaymentId)
                .orElse(null);

        if (alreadyUsed != null
            && !alreadyUsed.getId().equals(attempt.getId())) {

            throw new PaymentReconciliationException(
                "This Razorpay payment ID is already linked to another attempt");
        }

        attempt.setRazorpayPaymentId(razorpayPaymentId);
        attempt.setStatus(PaymentAttemptStatus.REFUND_REQUIRED);

        return toAdminResponse(
            paymentAttemptRepository.saveAndFlush(attempt));
    }

    private PaymentAdminResponse toAdminResponse(PaymentAttempt attempt) {

        return new PaymentAdminResponse(
            attempt.getId(),
            attempt.getUser().getEmail(),
            attempt.getRazorpayOrderId(),
            attempt.getRazorpayPaymentId(),
            attempt.getAmountPaise(),
            attempt.getCurrency(),
            attempt.getStatus(),
            attempt.getLocalOrderId(),
            attempt.getRefundId(),
            attempt.getCreatedAt()
        );
    }

    public static class CheckoutRecoveryException extends RuntimeException {

        public CheckoutRecoveryException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
