package com.learning.airline_reservation_system.application.services.booking;

import com.learning.airline_reservation_system.application.exceptions.BookingTotalNotPositiveException;
import com.learning.airline_reservation_system.application.exceptions.DuplicateBookingItemException;
import com.learning.airline_reservation_system.application.exceptions.EmptyBookingException;
import com.learning.airline_reservation_system.application.exceptions.StatusInvalidException;
import com.learning.airline_reservation_system.persistence.entities.booking.Booking;
import com.learning.airline_reservation_system.persistence.entities.booking.BookingItem;
import com.learning.airline_reservation_system.persistence.entities.booking.BookingStatus;
import com.learning.airline_reservation_system.persistence.entities.flight.Flight;
import com.learning.airline_reservation_system.persistence.entities.flight.FlightStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Set;

@Service
public class BookingValidationService {

    public void assertBookingIsPending(Booking booking) {
        if (booking == null || booking.getStatus() != BookingStatus.PENDING) {
            throw new StatusInvalidException("Booking must be in PENDING status to modify");
        }
    }

    public void assertFlightIsScheduled(Flight flight) {
        if (flight == null || flight.getStatus() != FlightStatus.SCHEDULED) {
            throw new StatusInvalidException("Flight must be SCHEDULED to be added or changed in booking");
        }
    }

    public void assertNoDuplicateItem(Long passengerId, Long flightId, Booking booking) {
        boolean duplicateExists =
                booking.getBookingItems().stream()
                        .anyMatch(item ->
                                item.getPassenger().getId().equals(passengerId) &&
                                        item.getFlight().getId().equals(flightId)
                        );

        if (duplicateExists) {
            throw new DuplicateBookingItemException(passengerId, flightId);
        }
    }

    public void assertBookingContainsItems(Set<BookingItem> bookingItems) {
        if (bookingItems == null || bookingItems.isEmpty()) {
            throw new EmptyBookingException("Cannot pay for empty booking");
        }
    }

    public void assertBookingTotalGreaterThenZero(BigDecimal total) {
        if (total == null || total.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BookingTotalNotPositiveException("Payment amount must be greater than zero");
        }
    }
}
