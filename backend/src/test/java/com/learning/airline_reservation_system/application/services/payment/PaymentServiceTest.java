package com.learning.airline_reservation_system.application.services.payment;

import com.learning.airline_reservation_system.application.exceptions.ResourceNotFoundException;
import com.learning.airline_reservation_system.application.mappers.PaymentMapper;
import com.learning.airline_reservation_system.application.services.booking.BookingValidationService;
import com.learning.airline_reservation_system.application.services.payment.publishers.BookingPaymentEventPublisher;
import com.learning.airline_reservation_system.persistence.dtos.payment.CreatePaymentRequest;
import com.learning.airline_reservation_system.persistence.dtos.payment.PaymentDTO;
import com.learning.airline_reservation_system.persistence.entities.booking.Booking;
import com.learning.airline_reservation_system.persistence.entities.booking.BookingItem;
import com.learning.airline_reservation_system.persistence.entities.booking.BookingStatus;
import com.learning.airline_reservation_system.persistence.entities.payment.Payment;
import com.learning.airline_reservation_system.persistence.entities.payment.PaymentProvider;
import com.learning.airline_reservation_system.persistence.entities.payment.PaymentStatus;
import com.learning.airline_reservation_system.persistence.repositories.BookingRepository;
import com.learning.airline_reservation_system.persistence.repositories.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    PaymentRepository paymentRepository;

    @Mock
    BookingRepository bookingRepository;

    @Mock
    BookingValidationService bookingValidationService;

    @Mock
    BookingPaymentEventPublisher events;

    @Mock
    PaymentMapper mapper;

    @Mock
    PaymentSearchService paymentSearchService;

    @InjectMocks
    PaymentService paymentService;

    private UUID bookingId;
    private Booking booking;
    private Payment payment;

    @BeforeEach
    void setup() {
        bookingId = UUID.randomUUID();
        booking = mock(Booking.class);
        payment = new Payment();
    }

    @Test
    void getPaymentById_success() {
        PaymentDTO dto = paymentDto();

        when(paymentRepository.findById(1L))
                .thenReturn(Optional.of(payment));
        when(mapper.toDTO(payment))
                .thenReturn(dto);

        PaymentDTO result = paymentService.getPaymentById(1L);

        assertNotNull(result);
        verify(paymentRepository).findById(1L);
        verify(mapper).toDTO(payment);
    }

    @Test
    void getPaymentById_notFound() {
        when(paymentRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> paymentService.getPaymentById(1L)
        );
    }

    @Test
    void search_returnsMappedResults() {
        when(paymentSearchService.search(bookingId))
                .thenReturn(List.of(payment, new Payment()));
        when(mapper.toDTO(any(Payment.class)))
                .thenReturn(paymentDto());

        List<PaymentDTO> result = paymentService.search(bookingId);

        assertEquals(2, result.size());
        verify(paymentSearchService).search(bookingId);
    }

    @Test
    void initiatePayment_success() {
        CreatePaymentRequest request = mock(CreatePaymentRequest.class);

        when(bookingRepository.findById(bookingId))
                .thenReturn(Optional.of(booking));
        when(booking.getBookingItems())
                .thenReturn(Set.of(new BookingItem()));
        when(booking.calculateTotal())
                .thenReturn(BigDecimal.valueOf(150));

        when(mapper.toEntity(request))
                .thenReturn(payment);
        when(mapper.toDTO(payment))
                .thenReturn(paymentDto());

        PaymentDTO result =
                paymentService.initiatePayment(bookingId, request);

        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(150), result.amount());
        assertEquals(PaymentStatus.CAPTURED, result.status());

        verify(bookingValidationService)
                .assertBookingIsPending(booking);
        verify(bookingValidationService)
                .assertBookingContainsItems(booking.getBookingItems());
        verify(bookingValidationService)
                .assertBookingTotalGreaterThenZero(BigDecimal.valueOf(150));

        verify(paymentRepository).save(payment);
        verify(events).publishInitiatedPayment(payment);
    }

    private PaymentDTO paymentDto() {
        return new PaymentDTO(
                bookingId,
                BigDecimal.valueOf(150),
                "USD",
                PaymentProvider.STRIPE,
                PaymentStatus.CAPTURED,
                "TXN-123",
                BookingStatus.PENDING,
                LocalDateTime.now()
        );
    }
}

