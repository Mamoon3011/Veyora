package com.Veyora.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PaymentReconciliationRequest(
        @NotBlank(message = "Razorpay payment ID is required") String razorpayPaymentId,
        @NotNull(message = "Existing Veyora order ID is required") @Positive(message = "Veyora order ID must be positive") Long localOrderId
) {
}
