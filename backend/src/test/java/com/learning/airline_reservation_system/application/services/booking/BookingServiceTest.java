package com.learning.airline_reservation_system.application.services.booking;

import com.learning.airline_reservation_system.application.exceptions.ResourceNotFoundException;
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
}
