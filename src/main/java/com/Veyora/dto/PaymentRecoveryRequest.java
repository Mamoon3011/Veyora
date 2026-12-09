
package com.Veyora.dto;

import jakarta.validation.constraints.NotBlank;

public record PaymentRecoveryRequest(

    @NotBlank(message = "Razorpay payment ID is required")
    String razorpayPaymentId

) {
}
