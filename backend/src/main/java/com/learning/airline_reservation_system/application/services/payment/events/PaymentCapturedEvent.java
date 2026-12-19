package com.learning.airline_reservation_system.application.services.payment.events;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentCapturedEvent(
        Long paymentId,
        UUID bookingId,
        BigDecimal amount,
        String currency,
        String transactionRef
) { }
