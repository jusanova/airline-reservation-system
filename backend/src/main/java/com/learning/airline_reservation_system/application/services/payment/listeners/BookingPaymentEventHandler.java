package com.learning.airline_reservation_system.application.services.payment.listeners;

import com.learning.airline_reservation_system.application.services.payment.events.PaymentCapturedEvent;
import com.learning.airline_reservation_system.persistence.entities.booking.Booking;
import com.learning.airline_reservation_system.persistence.entities.booking.BookingStatus;
import com.learning.airline_reservation_system.persistence.repositories.BookingRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class BookingPaymentEventHandler {

    private final BookingRepository bookingRepository;

    @EventListener
    public void onPaymentCaptured(PaymentCapturedEvent event) {

        log.info(">>> RECEIVED PAYMENT EVENT: {}", event);

        Booking booking = bookingRepository.findById(event.bookingId())
                .orElseThrow(() -> new IllegalStateException("Booking not found"));

        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            return;
        }

        booking.setStatus(BookingStatus.CONFIRMED);
        booking.generateTickets();
    }
}