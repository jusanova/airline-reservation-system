package com.learning.airline_reservation_system.application.services.booking;

import com.learning.airline_reservation_system.application.exceptions.NoSeatsAvailableException;
import com.learning.airline_reservation_system.application.exceptions.ResourceNotFoundException;
import com.learning.airline_reservation_system.application.services.flight.events.publishers.FlightEventPublisher;
import com.learning.airline_reservation_system.persistence.dtos.booking.CreateBookingItemRequest;
import com.learning.airline_reservation_system.persistence.entities.booking.BookingItem;
import com.learning.airline_reservation_system.persistence.entities.flight.Flight;
import com.learning.airline_reservation_system.persistence.entities.passenger.Passenger;
import com.learning.airline_reservation_system.persistence.repositories.FlightRepository;
import com.learning.airline_reservation_system.persistence.repositories.PassengerRepository;
import com.learning.airline_reservation_system.application.mappers.BookingMapper;
import com.learning.airline_reservation_system.persistence.dtos.booking.BookingDTO;
import com.learning.airline_reservation_system.persistence.entities.booking.Booking;
import com.learning.airline_reservation_system.persistence.entities.booking.BookingStatus;
import com.learning.airline_reservation_system.persistence.repositories.BookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    BookingRepository bookingRepository;

    @Mock
    BookingValidationService validationService;

    @Mock
    BookingMapper mapper;

    @Mock
    FlightRepository flightRepository;

    @Mock
    PassengerRepository passengerRepository;

    @Mock
    FlightEventPublisher flightEventPublisher;

    @InjectMocks
    BookingService bookingService;

    private Booking booking;
    private UUID bookingId;

    @BeforeEach
    void setup() {
        bookingId = UUID.randomUUID();
        booking = new Booking();
        booking.setId(bookingId);
        booking.setStatus(BookingStatus.PENDING);
    }

    @Test
    void getBookingById_success() {
        BookingDTO dto = new BookingDTO(
                bookingId,
                LocalDate.now(),
                "PENDING",
                List.of(),
                BigDecimal.ZERO
        );

        when(bookingRepository.findById(bookingId))
                .thenReturn(Optional.of(booking));
        when(mapper.toDto(booking))
                .thenReturn(dto);

        BookingDTO result = bookingService.getBookingById(bookingId);

        assertNotNull(result);
        assertEquals(bookingId, result.id());
        verify(bookingRepository).findById(bookingId);
        verify(mapper).toDto(booking);
    }

    @Test
    void getBookingById_notFound() {
        when(bookingRepository.findById(bookingId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> bookingService.getBookingById(bookingId)
        );
    }

    @Test
    void createBooking_success() {
        Booking savedBooking = new Booking();

        BookingDTO dto = new BookingDTO(
                UUID.randomUUID(),
                LocalDate.now(),
                "PENDING",
                List.of(),
                BigDecimal.ZERO
        );

        when(bookingRepository.save(any(Booking.class)))
                .thenReturn(savedBooking);
        when(mapper.toDto(savedBooking))
                .thenReturn(dto);

        BookingDTO result = bookingService.createBooking();

        assertNotNull(result);
        verify(bookingRepository).save(any(Booking.class));
        verify(mapper).toDto(savedBooking);
    }


    @Test
    void removeItemFromBooking_itemNotFound() {
        when(bookingRepository.findById(bookingId))
                .thenReturn(Optional.of(booking));

        assertThrows(
                ResourceNotFoundException.class,
                () -> bookingService.removeItemFromBooking(bookingId, 1L)
        );
    }

    @Test
    void clearBooking_success() {
        when(bookingRepository.findById(bookingId))
                .thenReturn(Optional.of(booking));

        bookingService.clearBooking(bookingId);

        verify(validationService).assertBookingIsPending(booking);
    }

    @Test
    void deleteBooking_setsCanceledStatus() {
        when(bookingRepository.findById(bookingId))
                .thenReturn(Optional.of(booking));

        bookingService.deleteBooking(bookingId);

        assertEquals(BookingStatus.CANCELED, booking.getStatus());
    }

    /* ===== seats ===== */

    private Flight flight(long id) {
        Flight flight = new Flight();
        flight.setId(id);
        flight.setFlightNumber("BT" + id);
        flight.setPrice(BigDecimal.TEN);
        return flight;
    }

    private BookingItem itemOn(Flight flight, long itemId) {
        BookingItem item = new BookingItem();
        item.setId(itemId);
        item.setFlight(flight);
        item.setBooking(booking);
        booking.addItem(item);
        return item;
    }

    private void stubAddItem(Flight flight) {
        Passenger passenger = new Passenger();
        passenger.setId(7L);
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(flightRepository.findById(flight.getId())).thenReturn(Optional.of(flight));
        when(passengerRepository.findById(7L)).thenReturn(Optional.of(passenger));
    }

    @Test
    void addItemToBooking_reservesSeat() {
        Flight flight = flight(1L);
        stubAddItem(flight);
        when(flightRepository.reserveSeat(1L)).thenReturn(1);
        when(mapper.createEntity(any())).thenReturn(new BookingItem());

        bookingService.addItemToBooking(bookingId, new CreateBookingItemRequest(1L, 7L, "EUR"));

        verify(flightRepository).reserveSeat(1L);
        verify(flightEventPublisher).publishUpdated(1L);
        assertEquals(1, booking.getBookingItems().size());
    }

    @Test
    void addItemToBooking_flightFull_throwsAndAddsNothing() {
        Flight flight = flight(1L);
        stubAddItem(flight);
        when(flightRepository.reserveSeat(1L)).thenReturn(0);

        assertThrows(
                NoSeatsAvailableException.class,
                () -> bookingService.addItemToBooking(bookingId, new CreateBookingItemRequest(1L, 7L, "EUR"))
        );
        assertTrue(booking.getBookingItems().isEmpty());
        verify(flightEventPublisher, never()).publishUpdated(any());
    }

    @Test
    void removeItemFromBooking_releasesSeat() {
        itemOn(flight(1L), 5L);
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));

        bookingService.removeItemFromBooking(bookingId, 5L);

        verify(flightRepository).releaseSeat(1L);
        assertTrue(booking.getBookingItems().isEmpty());
    }

    @Test
    void deleteBooking_pending_releasesAllSeats() {
        itemOn(flight(1L), 5L);
        itemOn(flight(2L), 6L);
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));

        bookingService.deleteBooking(bookingId);

        verify(flightRepository).releaseSeat(1L);
        verify(flightRepository).releaseSeat(2L);
        assertEquals(BookingStatus.CANCELED, booking.getStatus());
    }

    @Test
    void deleteBooking_alreadyCanceled_doesNotReleaseTwice() {
        itemOn(flight(1L), 5L);
        booking.setStatus(BookingStatus.CANCELED);
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));

        bookingService.deleteBooking(bookingId);

        verify(flightRepository, never()).releaseSeat(any());
    }

    @Test
    void changeFlight_movesSeat() {
        Flight oldFlight = flight(1L);
        Flight newFlight = flight(2L);
        BookingItem item = itemOn(oldFlight, 5L);
        Passenger passenger = new Passenger();
        passenger.setId(7L);
        item.setPassenger(passenger);
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(flightRepository.findById(2L)).thenReturn(Optional.of(newFlight));
        when(flightRepository.reserveSeat(2L)).thenReturn(1);

        bookingService.changeFlight(bookingId, 5L, 2L);

        verify(flightRepository).reserveSeat(2L);
        verify(flightRepository).releaseSeat(1L);
        assertSame(newFlight, item.getFlight());
    }

    @Test
    void expirePendingBookings_cancelsStaleAndReleasesSeats() {
        itemOn(flight(1L), 5L);
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(30);
        when(bookingRepository.findByStatusAndBookingDateBefore(BookingStatus.PENDING, cutoff))
                .thenReturn(List.of(booking));

        int expired = bookingService.expirePendingBookings(cutoff);

        assertEquals(1, expired);
        assertEquals(BookingStatus.CANCELED, booking.getStatus());
        verify(flightRepository).releaseSeat(1L);
    }
}
