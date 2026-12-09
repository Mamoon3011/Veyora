package com.Veyora.dto;

import com.Veyora.entity.PaymentAttemptStatus;
import java.time.LocalDateTime;

public record PaymentAdminResponse(
        Long paymentAttemptId,
        String customerEmail,
        String razorpayOrderId,
        String razorpayPaymentId,
        long amountPaise,
        String currency,
        PaymentAttemptStatus status,
        Long localOrderId,
        String refundId,
        LocalDateTime createdAt
) {
}
