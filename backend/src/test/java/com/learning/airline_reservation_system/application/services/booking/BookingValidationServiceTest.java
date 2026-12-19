package com.learning.airline_reservation_system.application.services.booking;

import com.learning.airline_reservation_system.application.exceptions.BookingTotalNotPositiveException;
import com.learning.airline_reservation_system.application.exceptions.DuplicateBookingItemException;
import com.learning.airline_reservation_system.application.exceptions.StatusInvalidException;
import com.learning.airline_reservation_system.persistence.entities.booking.Booking;
import com.learning.airline_reservation_system.persistence.entities.booking.BookingItem;
import com.learning.airline_reservation_system.persistence.entities.booking.BookingStatus;
import com.learning.airline_reservation_system.persistence.entities.flight.Flight;
import com.learning.airline_reservation_system.persistence.entities.flight.FlightStatus;
import com.learning.airline_reservation_system.persistence.entities.passenger.Passenger;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BookingValidationServiceTest {

    private final BookingValidationService service =
            new BookingValidationService();

    @Test
    void assertBookingIsPending_ok() {
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.PENDING);

        assertDoesNotThrow(() ->
                service.assertBookingIsPending(booking));
    }

    @Test
    void assertBookingIsPending_throwsException() {
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.CANCELED);

        assertThrows(
                StatusInvalidException.class,
                () -> service.assertBookingIsPending(booking)
        );
    }

    @Test
    void assertFlightIsScheduled_ok() {
        Flight flight = new Flight();
        flight.setStatus(FlightStatus.SCHEDULED);

        assertDoesNotThrow(() ->
                service.assertFlightIsScheduled(flight));
    }

    @Test
    void assertNoDuplicateItem_throwsException() {
        Booking booking = new Booking();

        Passenger passenger = new Passenger();
        passenger.setId(1L);

        Flight flight = new Flight();
        flight.setId(10L);

        BookingItem item = new BookingItem();
        item.setPassenger(passenger);
        item.setFlight(flight);

        booking.setBookingItems(Set.of(item));

        assertThrows(
                DuplicateBookingItemException.class,
                () -> service.assertNoDuplicateItem(1L, 10L, booking)
        );
    }

    @Test
    void assertBookingTotalGreaterThenZero_throwsException() {
        assertThrows(
                BookingTotalNotPositiveException.class,
                () -> service.assertBookingTotalGreaterThenZero(BigDecimal.ZERO)
        );
    }
}

