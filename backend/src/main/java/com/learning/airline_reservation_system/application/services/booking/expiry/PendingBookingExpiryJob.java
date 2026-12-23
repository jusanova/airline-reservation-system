package com.learning.airline_reservation_system.application.services.booking.expiry;

import com.learning.airline_reservation_system.application.services.booking.BookingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Periodically cancels bookings that stayed PENDING (not paid) for longer than
 * {@code booking.pending-ttl} (default 30 minutes), releasing their seats.
 */
@Slf4j
@Component
public class PendingBookingExpiryJob {

    private final BookingService bookingService;
    private final Duration pendingTtl;

    public PendingBookingExpiryJob(BookingService bookingService,
                                   @Value("${booking.pending-ttl:PT30M}") Duration pendingTtl) {
        this.bookingService = bookingService;
        this.pendingTtl = pendingTtl;
    }

    @Scheduled(fixedDelayString = "${booking.expiry-check-interval:PT1M}")
    public void expireStaleBookings() {
        int expired = bookingService.expirePendingBookings(LocalDateTime.now().minus(pendingTtl));
        if (expired > 0) {
            log.info("Canceled {} unpaid booking(s) older than {} and released their seats", expired, pendingTtl);
        }
    }
}
