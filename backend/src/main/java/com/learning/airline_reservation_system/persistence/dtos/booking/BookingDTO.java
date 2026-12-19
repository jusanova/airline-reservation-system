package com.learning.airline_reservation_system.persistence.dtos.booking;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record BookingDTO(
        UUID id,
        LocalDate bookingDate,
        String status,
        List<BookingItemDTO> items,
        BigDecimal total
) {
}
