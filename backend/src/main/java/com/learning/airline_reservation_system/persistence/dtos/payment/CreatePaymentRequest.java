package com.learning.airline_reservation_system.persistence.dtos.payment;

import jakarta.validation.constraints.NotBlank;

public record CreatePaymentRequest(
        @NotBlank
        String provider,

        @NotBlank
        String paymentMethodToken,

        @NotBlank
        String currency
) {
}
