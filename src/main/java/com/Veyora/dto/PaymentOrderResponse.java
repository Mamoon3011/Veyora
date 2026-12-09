package com.Veyora.dto;

public record PaymentOrderResponse(
        Long paymentAttemptId,
        String razorpayOrderId,
        String razorpayKeyId,
        long amountPaise,
        String currency,
        String merchantName
) {
}
