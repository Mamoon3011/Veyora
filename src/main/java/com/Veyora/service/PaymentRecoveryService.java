
package com.Veyora.service;

import com.Veyora.dto.PaymentAdminResponse;
import com.Veyora.dto.PaymentRecoveryRequest;
import com.Veyora.entity.PaymentAttempt;
import com.Veyora.entity.PaymentAttemptStatus;
import com.Veyora.exception.InvalidPaymentException;
import com.Veyora.exception.PaymentGatewayUnavailableException;
import com.Veyora.exception.PaymentReconciliationException;
import com.Veyora.exception.ResourceNotFoundException;
import com.Veyora.repository.PaymentAttemptRepository;

import com.razorpay.Entity;
import com.razorpay.Payment;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PaymentRecoveryService {

    private final ObjectProvider<RazorpayClient> razorpayClientProvider;
    private final PaymentAttemptRepository paymentAttemptRepository;
    private final PaymentRecoveryTransactionService transactionService;

    private final String keyId;
    private final String keySecret;

    public PaymentRecoveryService(
        ObjectProvider<RazorpayClient> razorpayClientProvider,
        PaymentAttemptRepository paymentAttemptRepository,
        PaymentRecoveryTransactionService transactionService,
        @Value("${razorpay.key-id:}") String keyId,
        @Value("${razorpay.key-secret:}") String keySecret) {

        this.razorpayClientProvider = razorpayClientProvider;
        this.paymentAttemptRepository = paymentAttemptRepository;
        this.transactionService = transactionService;
        this.keyId = keyId;
        this.keySecret = keySecret;
    }

    public PaymentAdminResponse recoverCapturedPayment(
        Long paymentAttemptId,
        PaymentRecoveryRequest request) {

        // Step 1: Find the local payment attempt.
        PaymentAttempt attempt =
            paymentAttemptRepository.findWithUserById(paymentAttemptId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Payment attempt not found"));

        if (attempt.getStatus() == PaymentAttemptStatus.REFUND_REQUIRED
            || attempt.getStatus() == PaymentAttemptStatus.REFUNDED) {

            throw new PaymentReconciliationException(
                "This payment already requires refund review");
        }

        if (attempt.getStatus() != PaymentAttemptStatus.CREATED
            && attempt.getStatus() != PaymentAttemptStatus.PAID) {

            throw new PaymentReconciliationException(
                "Only CREATED or already recovered PAID attempts can be processed");
        }

        // Step 2: Check Razorpay configuration.
        RazorpayClient client = requireClient();

        try {
            // Step 3: Fetch payment directly from Razorpay.
            Payment gatewayPayment =
                client.payments.fetch(request.razorpayPaymentId());

            String gatewayPaymentId =
                razorpayText(gatewayPayment, "id");

            String gatewayOrderId =
                razorpayText(gatewayPayment, "order_id");

            String gatewayStatus =
                razorpayText(gatewayPayment, "status");

            String gatewayCurrency =
                razorpayText(gatewayPayment, "currency");

            Object amountValue = gatewayPayment.get("amount");

            if (!(amountValue instanceof Number amountNumber)) {
                throw new InvalidPaymentException(
                    "Razorpay returned an invalid payment amount");
            }

            long gatewayAmountPaise = amountNumber.longValue();

            // Step 4: Validate captured status.
            if (!"captured".equalsIgnoreCase(gatewayStatus)) {
                throw new PaymentReconciliationException(
                    "Razorpay payment is not captured. Current status: "
                        + gatewayStatus);
            }

            // Step 5: Validate Payment ID and Razorpay Order ID.
            if (!request.razorpayPaymentId().equals(gatewayPaymentId)
                || !attempt.getRazorpayOrderId().equals(gatewayOrderId)) {

                throw new InvalidPaymentException(
                    "Razorpay payment ID or order ID does not match Veyora");
            }

            // Step 6: Validate payment amount and currency.
            if (gatewayAmountPaise != attempt.getAmountPaise()
                || !attempt.getCurrency().equalsIgnoreCase(gatewayCurrency)) {

                throw new PaymentReconciliationException(
                    "Captured payment amount or currency does not match the Veyora payment attempt");
            }

            // Step 7: Hand over to transactional recovery.
            try {
                return transactionService.completeRecovery(
                    paymentAttemptId,
                    request.razorpayPaymentId()
                );

            } catch (PaymentRecoveryTransactionService.CheckoutRecoveryException exception) {

                // The checkout transaction has rolled back.
                // Mark the captured payment for separate refund review.
                transactionService.markRefundRequired(
                    paymentAttemptId,
                    request.razorpayPaymentId()
                );

                throw new PaymentReconciliationException(
                    "Payment was captured, but Veyora checkout failed. " +
                        "The payment has been flagged for refund review.");
            }

        } catch (RazorpayException exception) {

            throw new PaymentGatewayUnavailableException(
                "Could not fetch payment details from Razorpay",
                exception);
        }
    }

    private RazorpayClient requireClient() {

        RazorpayClient client =
            razorpayClientProvider.getIfAvailable();

        if (client == null || keyId.isBlank() || keySecret.isBlank()) {

            throw new PaymentGatewayUnavailableException(
                "Razorpay is not configured. Check RAZORPAY_ENABLED, " +
                    "RAZORPAY_KEY_ID and RAZORPAY_KEY_SECRET.");
        }

        return client;
    }

    /**
     * Reads Razorpay SDK Entity fields safely.
     */
    private String razorpayText(Entity entity, String key) {

        Object value = entity.get(key);

        return value == null ? "" : value.toString();
    }
}
