package com.learning.airline_reservation_system.persistence.dtos.payment;

import com.learning.airline_reservation_system.persistence.entities.booking.BookingStatus;
import com.learning.airline_reservation_system.persistence.entities.payment.PaymentProvider;
import com.learning.airline_reservation_system.persistence.entities.payment.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record PaymentDTO(
        UUID bookingId,
        BigDecimal amount,
        String currency,
        PaymentProvider provider,
        PaymentStatus status,
        String transactionRef,
        BookingStatus bookingStatus,
        LocalDateTime createdAt
) {
}